package wiki.ecohub.gradle

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import java.util.TreeMap
import java.util.zip.ZipFile

private val PLATFORM_PACKAGES = listOf("net/minecraft/", "org/bukkit/", "io/papermc/", "com/mojang/")

/**
 * Verifies that every platform member referenced by a shaded NMS jar actually exists, and is
 * accessible, on the Minecraft version that jar is used for.
 *
 * NMS modules are compiled once against an old version and then relocated into jars for newer
 * versions. That trick breaks silently whenever Mojang or Paper removes a member, or narrows its
 * visibility, or adds an abstract method to a type the jar implements, or turns a class into an
 * interface, and the failure only surfaces at runtime as a [NoSuchMethodError], [NoSuchFieldError],
 * [IllegalAccessError], [AbstractMethodError] or [IncompatibleClassChangeError]. This task turns that into a build failure.
 */
@CacheableTask
abstract class NmsLinkageCheckTask : DefaultTask() {
    /**
     * The shaded NMS jar to check.
     */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val jar: RegularFileProperty

    /**
     * The platform classes of the Minecraft version the jar is used for.
     */
    @get:Classpath
    abstract val classpath: ConfigurableFileCollection

    /** Findings to tolerate, as `owner#name descriptor` (the exact text of a reported member). */
    @get:Input
    abstract val ignored: SetProperty<String>

    /**
     * The file the findings are written to, one per line.
     */
    @get:OutputFile
    abstract val report: RegularFileProperty

    /**
     * Check every eco class in the jar and write the report.
     *
     * @throws GradleException If any finding is not in [ignored].
     */
    @TaskAction
    fun check() {
        val jarFile = jar.get().asFile
        val problems = LinkedHashSet<String>()

        ZipFile(jarFile).use { zip ->
            ClassIndex(classpath.files.toList() + jarFile).use { classes ->
                for (entry in zip.entries()) {
                    if (!entry.name.endsWith(".class") || !entry.name.startsWith("wiki/ecohub/")) {
                        continue
                    }

                    val node = ClassNode(Opcodes.ASM9)

                    zip.getInputStream(entry).use {
                        ClassReader(it).accept(node, ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
                    }

                    checkClass(classes, node, problems)
                }
            }
        }

        problems.removeAll(ignored.get())

        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.writeText(problems.joinToString("\n"))

        if (problems.isNotEmpty()) {
            throw GradleException(
                "${problems.size} broken reference(s) in ${jarFile.name}:\n  " + problems.joinToString("\n  ")
            )
        }
    }

    private fun checkClass(classes: ClassIndex, node: ClassNode, problems: MutableSet<String>) {
        node.forEachReference(
            onMember = { owner, name, desc, isMethod ->
                checkMember(classes, node, owner, name, desc, isMethod, problems)
            },
            onType = { owner -> checkType(classes, node, owner, problems) }
        )
        node.forEachCall { owner, isInterface -> checkKind(classes, node, owner, isInterface, problems) }
        node.superName?.let { checkKind(classes, node, it, false, problems) }

        if (node.access and (Opcodes.ACC_ABSTRACT or Opcodes.ACC_INTERFACE) == 0) {
            checkImplemented(classes, node, problems)
        }
    }

    /**
     * Every abstract method a concrete class inherits from a platform type must be implemented
     * somewhere in its hierarchy, or calling it throws [AbstractMethodError].
     */
    private fun checkImplemented(classes: ClassIndex, node: ClassNode, problems: MutableSet<String>) {
        val abstracts = TreeMap<String, String>()
        val concrete = HashSet<String>()

        for (current in hierarchy(classes, node.name)) {
            // An unresolvable link in the hierarchy may be the one implementing it.
            val type = (if (current == node.name) node else classes.find(current)) ?: return

            for (method in type.methods) {
                if (method.access and Opcodes.ACC_STATIC != 0 || method.name.startsWith("<")) {
                    continue
                }

                val signature = "${method.name} ${method.desc}"

                if (method.access and Opcodes.ACC_ABSTRACT != 0) {
                    abstracts.putIfAbsent(signature, current)
                } else {
                    concrete += signature
                }
            }
        }

        for ((signature, declaring) in abstracts) {
            if (signature !in concrete && isPlatform(declaring)) {
                problems += "unimplemented method $declaring#$signature (referenced by ${node.name})"
            }
        }
    }

    /**
     * Calling a class as an interface, or the other way around, throws [IncompatibleClassChangeError].
     */
    private fun checkKind(
        classes: ClassIndex,
        from: ClassNode,
        owner: String,
        isInterface: Boolean,
        problems: MutableSet<String>
    ) {
        if (owner.startsWith("[") || !isPlatform(owner)) {
            return
        }

        val target = classes.find(owner) ?: return

        if ((target.access and Opcodes.ACC_INTERFACE != 0) != isInterface) {
            val (old, new) = if (isInterface) "interface" to "class" else "class" to "interface"
            problems += "$old is now $new $owner (referenced by ${from.name})"
        }
    }

    private fun checkType(classes: ClassIndex, from: ClassNode, owner: String, problems: MutableSet<String>) {
        if (owner.startsWith("[") || !isPlatform(owner)) {
            return
        }

        val target = classes.find(owner)

        if (target == null) {
            problems += "missing class $owner (referenced by ${from.name})"
        } else if (!isAccessible(classes, from, target.access, target.name, owner)) {
            problems += "inaccessible class $owner (referenced by ${from.name})"
        }
    }

    private fun checkMember(
        classes: ClassIndex,
        from: ClassNode,
        owner: String,
        name: String,
        desc: String,
        isMethod: Boolean,
        problems: MutableSet<String>
    ) {
        if (owner.startsWith("[") || !isPlatform(owner)) {
            return
        }

        checkType(classes, from, owner, problems)

        if (classes.find(owner) == null) {
            return
        }

        val kind = if (isMethod) "method" else "field"
        val label = "$owner#$name $desc (referenced by ${from.name})"

        val access = findMember(classes, owner, name, desc, isMethod)

        if (access == null) {
            problems += "missing $kind $label"
            return
        }

        if (!isAccessible(classes, from, access, declaringClass(classes, owner, name, desc, isMethod), owner)) {
            problems += "inaccessible $kind $label"
        }
    }

    /** The access flags of a member declared directly on [node], or null if it has no such member. */
    private fun declaredAccess(node: ClassNode, name: String, desc: String, isMethod: Boolean): Int? =
        if (isMethod) {
            node.methods.firstOrNull { it.name == name && it.desc == desc }?.access
        } else {
            node.fields.firstOrNull { it.name == name && it.desc == desc }?.access
        }

    private fun findMember(classes: ClassIndex, owner: String, name: String, desc: String, isMethod: Boolean): Int? {
        for (current in hierarchy(classes, owner)) {
            // An unresolvable link in the hierarchy means we cannot prove absence.
            val node = classes.find(current) ?: return Opcodes.ACC_PUBLIC

            declaredAccess(node, name, desc, isMethod)?.let { return it }
        }

        return null
    }

    private fun declaringClass(classes: ClassIndex, owner: String, name: String, desc: String, isMethod: Boolean): String {
        for (current in hierarchy(classes, owner)) {
            val node = classes.find(current) ?: return current

            if (declaredAccess(node, name, desc, isMethod) != null) {
                return current
            }
        }

        return owner
    }

    private fun hierarchy(classes: ClassIndex, owner: String): List<String> {
        val seen = LinkedHashSet<String>()
        val queue = ArrayDeque(listOf(owner))

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            if (!seen.add(current)) {
                continue
            }

            val node = classes.find(current) ?: continue

            node.superName?.let { queue.addLast(it) }
            queue.addAll(node.interfaces)
        }

        return seen.toList()
    }

    private fun isAccessible(classes: ClassIndex, from: ClassNode, access: Int, declaring: String, owner: String): Boolean {
        if (access and Opcodes.ACC_PUBLIC != 0) {
            return true
        }

        if (samePackage(from.name, declaring) || samePackage(from.name, owner)) {
            return true
        }

        // Protected members are reachable from subclasses.
        return access and Opcodes.ACC_PROTECTED != 0 && classes.isSubclassOf(from.name, declaring)
    }

    private fun samePackage(a: String, b: String): Boolean =
        a.substringBeforeLast('/', "") == b.substringBeforeLast('/', "")

    private fun isPlatform(owner: String): Boolean =
        PLATFORM_PACKAGES.any { owner.startsWith(it) }
}
