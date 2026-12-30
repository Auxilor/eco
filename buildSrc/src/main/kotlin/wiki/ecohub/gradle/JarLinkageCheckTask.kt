package wiki.ecohub.gradle

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.objectweb.asm.ClassReader
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import java.util.zip.ZipFile

/** Everything the plugin jar owns, including the libraries relocated beneath it. */
private const val OWNED_PREFIX = "wiki/ecohub/"

/**
 * Verifies that every reference inside the shaded plugin jar to eco's own or relocated classes
 * actually resolves within that jar.
 *
 * What is compiled against and what is shipped can differ: vendored plugin jars bundle their own
 * copies of libraries eco shades, and an old bStats inside one of them once made eco compile against
 * a constructor the shipped bStats doesn't have. Nothing notices until the plugin fails to enable on
 * a server, and a unit test only notices if it happens to reach that exact line.
 */
@CacheableTask
abstract class JarLinkageCheckTask : DefaultTask() {
    /**
     * The jar to check.
     */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val jar: RegularFileProperty

    /**
     * The file the findings are written to, one per line.
     */
    @get:OutputFile
    abstract val report: RegularFileProperty

    /**
     * Check every class in the jar against the jar itself and write the report.
     *
     * @throws GradleException If there are any findings.
     */
    @TaskAction
    fun check() {
        val jarFile = jar.get().asFile
        val problems = sortedSetOf<String>()

        ZipFile(jarFile).use { zip ->
            ClassIndex(listOf(jarFile)).use { classes ->
                for (entry in zip.entries()) {
                    if (!entry.name.endsWith(".class")) {
                        continue
                    }

                    val node = ClassNode(Opcodes.ASM9)

                    zip.getInputStream(entry).use {
                        ClassReader(it).accept(node, ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES)
                    }

                    node.forEachReference(
                        onMember = { owner, name, desc, isMethod ->
                            checkMember(classes, node, owner, name, desc, isMethod, problems)
                        },
                        onType = { owner -> checkType(classes, node, owner, problems) }
                    )
                }
            }
        }

        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()
        reportFile.writeText(problems.joinToString("\n"))

        if (problems.isNotEmpty()) {
            throw GradleException(
                "${problems.size} broken reference(s) in ${jarFile.name}:\n  " + problems.joinToString("\n  ")
            )
        }
    }

    private fun checkType(classes: ClassIndex, from: ClassNode, owner: String, problems: MutableSet<String>) {
        if (owner.startsWith(OWNED_PREFIX) && classes.find(owner) == null) {
            problems += "missing class $owner (referenced by ${from.name})"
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
        if (!owner.startsWith(OWNED_PREFIX)) {
            return
        }

        checkType(classes, from, owner, problems)

        if (classes.find(owner) != null && !canResolve(classes, owner, name, desc, isMethod)) {
            val kind = if (isMethod) "method" else "field"
            problems += "missing $kind $owner#$name $desc (referenced by ${from.name})"
        }
    }

    /**
     * False only when the member is provably absent. A class whose parent isn't in the jar, such as
     * one extending a Bukkit type, might inherit the member from there, so it gets the benefit of
     * the doubt -- except for a constructor, which is never inherited.
     */
    private fun canResolve(classes: ClassIndex, owner: String, name: String, desc: String, isMethod: Boolean): Boolean {
        if (name == "<init>") {
            return classes.find(owner)?.declares(name, desc, isMethod) ?: true
        }

        val seen = HashSet<String>()
        val queue = ArrayDeque(listOf(owner))

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            if (!seen.add(current)) {
                continue
            }

            val node = classes.find(current) ?: return true

            if (node.declares(name, desc, isMethod)) {
                return true
            }

            node.superName?.let { queue.addLast(it) }
            queue.addAll(node.interfaces)
        }

        return false
    }

    private fun ClassNode.declares(name: String, desc: String, isMethod: Boolean): Boolean =
        if (isMethod) {
            methods.any { it.name == name && it.desc == desc }
        } else {
            fields.any { it.name == name && it.desc == desc }
        }
}
