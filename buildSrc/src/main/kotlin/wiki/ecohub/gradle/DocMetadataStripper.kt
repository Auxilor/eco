package wiki.ecohub.gradle

import org.gradle.api.GradleException
import org.gradle.api.logging.Logger
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.objectweb.asm.tree.AbstractInsnNode
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.FrameNode
import org.objectweb.asm.tree.IincInsnNode
import org.objectweb.asm.tree.InsnList
import org.objectweb.asm.tree.InsnNode
import org.objectweb.asm.tree.JumpInsnNode
import org.objectweb.asm.tree.LabelNode
import org.objectweb.asm.tree.LdcInsnNode
import org.objectweb.asm.tree.LookupSwitchInsnNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.MethodNode
import org.objectweb.asm.tree.TableSwitchInsnNode
import org.objectweb.asm.tree.VarInsnNode
import org.objectweb.asm.tree.analysis.Analyzer
import org.objectweb.asm.tree.analysis.AnalyzerException
import org.objectweb.asm.tree.analysis.BasicInterpreter
import org.objectweb.asm.tree.analysis.BasicValue
import org.objectweb.asm.tree.analysis.BasicVerifier
import org.objectweb.asm.tree.analysis.Frame
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

private const val BUILDER = "wiki/ecohub/config/ConfigArgumentsBuilder"

private const val ARG_TYPE = "wiki/ecohub/config/ArgType"

private const val DEFAULT_SUFFIX = "\$default"

/** The classes whose subclasses carry the wiki metadata. */
private val ROOTS = setOf(
    "wiki/ecohub/core/registry/Compilable",
    "wiki/ecohub/game/entity/ai/GoalDeserializer",
    "wiki/ecohub/rules/trigger/Trigger"
)

/** The classes that declare the metadata getters, which keep them so the API is unchanged. */
private val DECLARING = ROOTS + "wiki/ecohub/rules/filter/Filter"

/** The no-argument getters that only feed the wiki. */
private val GETTERS = setOf(
    "getDescription",
    "getCategories",
    "getAdditionalInfo",
    "getParameterDescriptions",
    "getValueType",
    "getValueEnumClass"
)

/** The [BUILDER] parameters that only feed ArgumentMeta. */
private val DOC_PARAMETERS = setOf(
    "description",
    "type",
    "choices",
    "default",
    "schema",
    "example",
    "mapKeyType",
    "mapValueType",
    "enumClass",
    "mapKeyEnumClass",
    "mapValueEnumClass"
)

/** The [BUILDER] methods whose arguments are kept apart from the [DOC_PARAMETERS]. */
private val ARGUMENT_METHODS = setOf("require", "optional")

/** The [BUILDER] methods that only feed ArgumentMeta, so the whole call goes. */
private val DOC_METHODS = setOf("describe", "describeInherit")

/** A [BUILDER] method by name and parameter class simple names, which relocation leaves alone. */
private data class BuilderMethod(val name: String, val parameters: List<String>) {
    constructor(name: String, parameters: Collection<Type>) : this(name, parameters.map { it.className.substringAfterLast('.') })
}

private class Edit(val start: Int, val end: Int, val replacement: List<AbstractInsnNode>)

private class Stats {
    var getters = 0
    var fields = 0
    var arguments = 0
    var calls = 0
    var classes = 0
    var reverted = 0
}

/**
 * Removes the wiki-only metadata from the compiled effects, conditions, triggers, filters,
 * mutators and mob AI goals in a shaded jar: the description, categories, additional info, parameter description
 * and filter value type overrides, the documentation arguments of every ConfigArgumentsBuilder
 * call, the describe calls, and schema classes that nothing references afterwards.
 *
 * None of these are read at runtime. The wiki parser reads them from source, so the plain jars
 * and the sources keep them.
 *
 * Every change is limited to straight-line code that the verifier passes afterwards. Anything
 * else is left as compiled, so the worst case is metadata that stays in the jar.
 *
 * @param classpath The classes the jar compiles against, for superclasses outside it.
 */
internal class DocMetadataStripper(classpath: Collection<File>) {
    private val classpath = classpath.toList()

    /**
     * Strip the metadata from a jar in place.
     *
     * @param jar The jar.
     * @param logger The logger for the summary.
     */
    fun strip(jar: File, logger: Logger) {
        val entries = ZipFile(jar).use { zip ->
            zip.entries().toList().map { it to zip.getInputStream(it).use { input -> input.readBytes() } }
        }

        val classes = entries
            .filter { (entry, _) -> entry.name.endsWith(".class") }
            .associate { (entry, bytes) -> entry.name.removeSuffix(".class") to bytes }

        val stats = Stats()

        val output = SuperclassIndex(classpath, classes).use { hierarchy ->
            val builder = builderMethods(hierarchy.bytes(BUILDER) ?: return)
            val schemaCandidates = mutableSetOf<String>()

            val stripped = classes.mapValues { (_, bytes) ->
                stripClass(bytes, hierarchy, builder, schemaCandidates, stats, logger)
            }

            checkNoReaders(stripped, hierarchy)

            val unreferenced = unreferencedClasses(schemaCandidates, stripped)
            stats.classes = unreferenced.size

            stripped.filterKeys { name -> name !in unreferenced }
        }

        if (output.size == classes.size && output.all { (name, bytes) -> bytes === classes[name] }) {
            return
        }

        val temporary = File(jar.parentFile, "${jar.name}.stripping")

        ZipOutputStream(temporary.outputStream().buffered()).use { zip ->
            for ((entry, bytes) in entries) {
                val name = entry.name.removeSuffix(".class")
                val content = if (entry.name.endsWith(".class")) output[name] ?: continue else bytes

                zip.putNextEntry(ZipEntry(entry.name).apply { time = entry.time })
                zip.write(content)
                zip.closeEntry()
            }
        }

        Files.move(temporary.toPath(), jar.toPath(), StandardCopyOption.REPLACE_EXISTING)

        logger.lifecycle(
            "Stripped doc metadata from ${jar.name}: ${stats.getters} getters, ${stats.fields} fields, " +
                "${stats.arguments} arguments, ${stats.calls} describe calls, ${stats.classes} schema classes" +
                if (stats.reverted > 0) ", ${stats.reverted} classes left as compiled" else ""
        )
    }

    private fun builderMethods(bytes: ByteArray): Map<BuilderMethod, List<String>> {
        val node = ClassNode(Opcodes.ASM9).also { ClassReader(bytes).accept(it, ClassReader.SKIP_FRAMES) }

        return node.methods
            .filter { it.name in ARGUMENT_METHODS && it.access and (Opcodes.ACC_STATIC or Opcodes.ACC_SYNTHETIC) == 0 }
            .associate { method ->
                val parameters = Type.getArgumentTypes(method.desc)
                var slot = 1

                val names = parameters.map { parameter ->
                    val name = method.localVariables?.firstOrNull { it.index == slot }?.name
                        ?: throw GradleException("$BUILDER.${method.name} has no parameter names, compile eco-kernel with debug info")
                    slot += parameter.size
                    name
                }

                BuilderMethod(method.name, parameters.toList()) to names
            }
    }

    private fun stripClass(
        bytes: ByteArray,
        hierarchy: SuperclassIndex,
        builder: Map<BuilderMethod, List<String>>,
        schemaCandidates: MutableSet<String>,
        stats: Stats,
        logger: Logger
    ): ByteArray {
        val node = ClassNode(Opcodes.ASM9).also { ClassReader(bytes).accept(it, ClassReader.EXPAND_FRAMES) }
        val isFamily = node.name !in DECLARING && hierarchy.isBelowRoot(node.name)

        val getters = if (isFamily) {
            node.methods.filter { it.name in GETTERS && Type.getArgumentTypes(it.desc).isEmpty() && it.access and Opcodes.ACC_STATIC == 0 }
        } else {
            emptyList()
        }

        val edits = mutableMapOf<MethodNode, MutableList<Edit>>()
        val removedTypes = mutableSetOf<String>()
        var arguments = 0
        var calls = 0
        var fields = 0

        for (method in node.methods) {
            if (method in getters) {
                continue
            }

            val frames = analyze(node.name, method) ?: continue
            val methodEdits = builderEdits(method, frames, builder)

            arguments += methodEdits.count { it.replacement.isNotEmpty() }
            calls += methodEdits.count { it.replacement.isEmpty() }
            edits.getOrPut(method) { mutableListOf() } += methodEdits
        }

        val removedFields = mutableListOf<String>()

        for (getter in getters) {
            val field = backingField(node, getter) ?: continue
            val initializers = fieldInitializers(node, field, getters, edits) ?: continue

            for ((method, edit) in initializers) {
                edits.getOrPut(method) { mutableListOf() } += edit
            }

            removedFields += field
            fields++
        }

        if (getters.isEmpty() && edits.values.all { it.isEmpty() }) {
            return bytes
        }

        val modified = mutableListOf<MethodNode>()

        for ((method, methodEdits) in edits) {
            if (apply(method, methodEdits, removedTypes)) {
                modified += method
            }
        }

        node.methods.removeAll(getters)
        node.fields.removeAll { it.name in removedFields }

        val verified = modified.all { method ->
            try {
                Analyzer(BasicVerifier()).analyze(node.name, method)
                true
            } catch (exception: Exception) {
                logger.warn("Left ${node.name} as compiled, ${method.name} failed verification: ${exception.message}")
                false
            }
        }

        if (!verified) {
            stats.reverted++
            return bytes
        }

        stats.getters += getters.size
        stats.fields += fields
        stats.arguments += arguments
        stats.calls += calls
        schemaCandidates += removedTypes

        return ClassWriter(0).also { node.accept(it) }.toByteArray()
    }

    private fun analyze(owner: String, method: MethodNode): Array<Frame<BasicValue>?>? {
        if (method.instructions.size() == 0) {
            return null
        }

        return try {
            Analyzer(BasicInterpreter()).analyze(owner, method)
        } catch (_: AnalyzerException) {
            null
        }
    }

    private fun builderEdits(
        method: MethodNode,
        frames: Array<Frame<BasicValue>?>,
        builder: Map<BuilderMethod, List<String>>
    ): List<Edit> {
        val instructions = method.instructions.toArray()
        val targets = jumpTargets(method)
        val edits = mutableListOf<Edit>()

        for ((index, instruction) in instructions.withIndex()) {
            if (instruction !is MethodInsnNode || instruction.owner != BUILDER) {
                continue
            }

            val frame = frames[index] ?: continue
            val isDefault = instruction.name.endsWith(DEFAULT_SUFFIX)
            val name = instruction.name.removeSuffix(DEFAULT_SUFFIX)
            val parameters = Type.getArgumentTypes(instruction.desc)
            val stackArguments = parameters.size + if (instruction.opcode == Opcodes.INVOKESTATIC) 0 else 1
            val base = frame.stackSize - stackArguments

            if (name in DOC_METHODS) {
                val start = valueStart(frames, index, base) ?: continue
                if (Type.getReturnType(instruction.desc) == Type.VOID_TYPE && isStraight(instructions, frames, targets, start, index + 1)) {
                    edits += Edit(start, index + 1, emptyList())
                }
                continue
            }

            if (name !in ARGUMENT_METHODS) {
                continue
            }

            val real = if (isDefault) parameters.drop(1).dropLast(2) else parameters.toList()
            val names = builder[BuilderMethod(name, real)] ?: continue
            val firstSlot = stackArguments - parameters.size + if (isDefault) 1 else 0

            var end = if (isDefault) valueStart(frames, index, base + firstSlot + real.size) ?: continue else index

            for (parameter in real.indices.reversed()) {
                val start = valueStart(frames, end, base + firstSlot + parameter)
                    ?.let { withTemporaries(instructions, frames, it, end) } ?: break
                val parameterName = names[parameter]

                if (parameterName in DOC_PARAMETERS && !isDefaultValue(instructions, start, end) &&
                    isStraight(instructions, frames, targets, start, end)
                ) {
                    edits += Edit(start, end, listOf(defaultValue(parameterName)))
                }

                end = start
            }
        }

        return edits
    }

    private fun backingField(node: ClassNode, getter: MethodNode): String? {
        val real = getter.instructions.filter { it.opcode >= 0 }
        val read = real.getOrNull(real.size - 2) as? FieldInsnNode ?: return null

        if (real.last().opcode != Opcodes.ARETURN || read.owner != node.name ||
            read.opcode != Opcodes.GETSTATIC && read.opcode != Opcodes.GETFIELD
        ) {
            return null
        }

        return read.name
    }

    private fun fieldInitializers(
        node: ClassNode,
        field: String,
        getters: List<MethodNode>,
        pending: Map<MethodNode, List<Edit>>
    ): List<Pair<MethodNode, Edit>>? {
        val initializers = mutableListOf<Pair<MethodNode, Edit>>()

        for (method in node.methods) {
            if (method in getters) {
                continue
            }

            val instructions = method.instructions.toArray()
            val uses = instructions.withIndex().filter { (_, it) -> it is FieldInsnNode && it.owner == node.name && it.name == field }

            if (uses.isEmpty()) {
                continue
            }

            if (method.name != "<init>" && method.name != "<clinit>") {
                return null
            }

            val frames = analyze(node.name, method) ?: return null
            val targets = jumpTargets(method)

            for ((index, use) in uses) {
                if (use.opcode != Opcodes.PUTSTATIC && use.opcode != Opcodes.PUTFIELD) {
                    return null
                }

                val frame = frames[index] ?: return null
                val consumed = if (use.opcode == Opcodes.PUTFIELD) 2 else 1
                val start = valueStart(frames, index, frame.stackSize - consumed)
                    ?.let { withTemporaries(instructions, frames, it, index + 1) } ?: return null

                if (!isStraight(instructions, frames, targets, start, index + 1) ||
                    pending[method].orEmpty().any { it.start < index + 1 && start < it.end }
                ) {
                    return null
                }

                initializers += method to Edit(start, index + 1, emptyList())
            }
        }

        return initializers
    }

    /** The index where the value occupying stack slot [height] starts being pushed, before [end]. */
    private fun valueStart(frames: Array<Frame<BasicValue>?>, end: Int, height: Int): Int? {
        var index = end - 1

        while (index >= 0) {
            val size = frames[index]?.stackSize ?: return null

            if (size == height) {
                return index
            }

            if (size < height) {
                return null
            }

            index--
        }

        return null
    }

    /**
     * Moves [start] back over the statements before it that build a temporary its value loads,
     * such as the array Kotlin fills in a local for listOf or setOf. Only moves when every such
     * local is written within those statements, so locals like `this` keep [start] where it is.
     */
    private fun withTemporaries(
        instructions: Array<AbstractInsnNode>,
        frames: Array<Frame<BasicValue>?>,
        start: Int,
        end: Int
    ): Int {
        val height = frames[start]?.stackSize ?: return start
        val pending = (loads(instructions, start, end) - stores(instructions, start, end)).toMutableSet()
        var candidate = start

        while (pending.isNotEmpty()) {
            val last = (candidate - 1 downTo 0).firstOrNull { instructions[it].opcode >= 0 } ?: return start
            val previous = valueStart(frames, last + 1, height) ?: return start
            val written = stores(instructions, previous, last + 1)

            if (pending.none { it in written || it in loads(instructions, previous, last + 1) }) {
                return start
            }

            pending -= written
            pending += loads(instructions, previous, last + 1) - written
            candidate = previous
        }

        return candidate
    }

    private fun stores(instructions: Array<AbstractInsnNode>, start: Int, end: Int): Set<Int> =
        (start until end)
            .mapNotNull { instructions[it] as? VarInsnNode }
            .filter { it.opcode in Opcodes.ISTORE..Opcodes.ASTORE }
            .map { it.`var` }
            .toSet()

    private fun loads(instructions: Array<AbstractInsnNode>, start: Int, end: Int): Set<Int> =
        (start until end)
            .mapNotNull { instructions[it] as? VarInsnNode }
            .filter { it.opcode in Opcodes.ILOAD..Opcodes.ALOAD }
            .map { it.`var` }
            .toSet()

    private fun isStraight(
        instructions: Array<AbstractInsnNode>,
        frames: Array<Frame<BasicValue>?>,
        targets: Set<LabelNode>,
        start: Int,
        end: Int
    ): Boolean {
        val height = frames[start]?.stackSize ?: return false
        val stored = mutableSetOf<Int>()

        for (index in start until end) {
            val instruction = instructions[index]
            val size = frames[index]?.stackSize ?: return false

            if (size < height) {
                return false
            }

            when (instruction) {
                is JumpInsnNode, is TableSwitchInsnNode, is LookupSwitchInsnNode, is FrameNode -> return false
                is LabelNode -> if (instruction in targets) return false
                is VarInsnNode -> if (instruction.opcode in Opcodes.ISTORE..Opcodes.ASTORE) stored += instruction.`var`
                is IincInsnNode -> return false
            }

            when (instruction.opcode) {
                Opcodes.ATHROW, Opcodes.MONITORENTER, Opcodes.MONITOREXIT,
                in Opcodes.IRETURN..Opcodes.RETURN -> return false
            }
        }

        return stored.isEmpty() || storesAreDead(instructions, end, stored)
    }

    /** If nothing after [end] reads the locals in [stored] before writing them again. */
    private fun storesAreDead(instructions: Array<AbstractInsnNode>, end: Int, stored: Set<Int>): Boolean {
        val pending = stored.toMutableSet()
        val labelsBefore = instructions.take(end).filterIsInstance<LabelNode>().toSet()

        for (index in end until instructions.size) {
            if (pending.isEmpty()) {
                return true
            }

            when (val instruction = instructions[index]) {
                is FrameNode -> return false
                is JumpInsnNode -> if (instruction.label in labelsBefore) return false
                is VarInsnNode -> if (instruction.`var` in pending) {
                    if (instruction.opcode in Opcodes.ISTORE..Opcodes.ASTORE) pending -= instruction.`var` else return false
                }
                is IincInsnNode -> if (instruction.`var` in pending) return false
            }
        }

        return true
    }

    private fun jumpTargets(method: MethodNode): Set<LabelNode> {
        val targets = mutableSetOf<LabelNode>()

        for (instruction in method.instructions) {
            when (instruction) {
                is JumpInsnNode -> targets += instruction.label
                is TableSwitchInsnNode -> {
                    targets += instruction.dflt
                    targets += instruction.labels
                }
                is LookupSwitchInsnNode -> {
                    targets += instruction.dflt
                    targets += instruction.labels
                }
            }
        }

        for (block in method.tryCatchBlocks) {
            targets += block.start
            targets += block.end
            targets += block.handler
        }

        return targets
    }

    private fun isDefaultValue(instructions: Array<AbstractInsnNode>, start: Int, end: Int): Boolean {
        val real = (start until end).map { instructions[it] }.filter { it.opcode >= 0 }
        return real.size == 1 && real[0].opcode == Opcodes.ACONST_NULL
    }

    private fun defaultValue(parameter: String): AbstractInsnNode = when (parameter) {
        "description" -> LdcInsnNode("")
        "type" -> FieldInsnNode(Opcodes.GETSTATIC, ARG_TYPE, "ANY", "L$ARG_TYPE;")
        "choices" -> MethodInsnNode(Opcodes.INVOKESTATIC, "java/util/Collections", "emptyList", "()Ljava/util/List;", false)
        else -> InsnNode(Opcodes.ACONST_NULL)
    }

    private fun apply(method: MethodNode, edits: List<Edit>, removedTypes: MutableSet<String>): Boolean {
        val instructions = method.instructions.toArray()
        var lastStart = Int.MAX_VALUE
        var changed = false

        for (edit in edits.sortedByDescending { it.start }) {
            if (edit.end > lastStart) {
                continue
            }

            method.instructions.insertBefore(instructions[edit.start], InsnList().apply { edit.replacement.forEach(::add) })

            for (index in edit.start until edit.end) {
                val instruction = instructions[index]

                if (instruction.opcode < 0) {
                    continue
                }

                val constant = (instruction as? LdcInsnNode)?.cst
                if (constant is Type && constant.sort == Type.OBJECT) {
                    removedTypes += constant.internalName
                }

                method.instructions.remove(instruction)
            }

            lastStart = edit.start
            changed = true
        }

        return changed
    }

    private fun checkNoReaders(classes: Map<String, ByteArray>, hierarchy: SuperclassIndex) {
        val readers = sortedSetOf<String>()

        for ((name, bytes) in classes) {
            val node = ClassNode(Opcodes.ASM9).also { ClassReader(bytes).accept(it, ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES) }

            for (method in node.methods) {
                for (instruction in method.instructions) {
                    if (instruction is MethodInsnNode && instruction.name in GETTERS &&
                        Type.getArgumentTypes(instruction.desc).isEmpty() &&
                        (instruction.owner in ROOTS || hierarchy.isBelowRoot(instruction.owner))
                    ) {
                        readers += "$name.${method.name} reads ${instruction.owner}.${instruction.name}"
                    }
                }
            }
        }

        if (readers.isNotEmpty()) {
            throw GradleException(
                "Doc metadata is read at runtime, so it can't be stripped:\n  " + readers.joinToString("\n  ")
            )
        }
    }

    private fun unreferencedClasses(candidates: Set<String>, classes: Map<String, ByteArray>): Set<String> {
        val present = candidates.filter { it in classes }.toSet()

        if (present.isEmpty()) {
            return emptySet()
        }

        fun ownerOf(name: String) = present.firstOrNull { name == it || name.startsWith("$it$") }

        val referenced = mutableSetOf<String>()

        for ((name, bytes) in classes) {
            val self = ownerOf(name)
            val reader = ClassReader(bytes)

            for (item in 1 until reader.itemCount) {
                val offset = reader.getItem(item)
                if (offset == 0 || reader.readByte(offset - 1) != 1) {
                    continue
                }

                val text = String(bytes, offset + 2, reader.readUnsignedShort(offset), Charsets.UTF_8)
                for (candidate in present) {
                    if (candidate != self && text.contains(candidate)) {
                        referenced += candidate
                    }
                }
            }
        }

        val removed = present - referenced
        return classes.keys.filter { name -> ownerOf(name) in removed }.toSet()
    }
}

/**
 * Superclass lookups across the jar being stripped and its compile classpath, which holds jars
 * and class directories.
 */
private class SuperclassIndex(
    classpath: List<File>,
    private val local: Map<String, ByteArray>
) : AutoCloseable {
    private val zips = classpath.filter { it.isFile && it.name.endsWith(".jar") }.map(::ZipFile)
    private val directories = classpath.filter { it.isDirectory }
    private val superclasses = HashMap<String, String?>()
    private val belowRoot = HashMap<String, Boolean>()

    fun bytes(name: String): ByteArray? {
        local[name]?.let { return it }

        for (zip in zips) {
            val entry = zip.getEntry("$name.class") ?: continue
            return zip.getInputStream(entry).use { it.readBytes() }
        }

        return directories.map { File(it, "$name.class") }.firstOrNull { it.isFile }?.readBytes()
    }

    private fun superclass(name: String): String? {
        if (name in superclasses) {
            return superclasses[name]
        }

        return bytes(name)?.let { ClassReader(it).superName }.also { superclasses[name] = it }
    }

    /** If [name] extends one of the [ROOTS], directly or not. */
    fun isBelowRoot(name: String): Boolean = belowRoot.getOrPut(name) {
        var current = superclass(name)

        while (current != null) {
            if (current in ROOTS) {
                return@getOrPut true
            }

            current = superclass(current)
        }

        false
    }

    override fun close() {
        zips.forEach(ZipFile::close)
    }
}
