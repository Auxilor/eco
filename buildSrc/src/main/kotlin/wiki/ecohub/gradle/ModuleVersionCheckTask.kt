package wiki.ecohub.gradle

import org.gradle.api.Action
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import java.security.MessageDigest
import java.util.HexFormat
import javax.inject.Inject

/**
 * Fails if a module's shaded jar differs from the one already published under the same version.
 *
 * Publishing skips versions that are already on the repository, so without this a changed module whose
 * `moduleVersion` was not raised would silently never ship. Jars are compared, not sources, as a change
 * to eco-kernel, buildSrc or a dependency can change a module's jar too.
 */
@UntrackedTask(because = "Compares against a remote repository")
abstract class ModuleVersionCheckTask : DefaultTask() {
    /** A module's shaded jar, and what it is published as. */
    interface ModuleJar {
        /** The Gradle path of the module's project. */
        @get:Input
        val path: Property<String>

        /** The published group ID. */
        @get:Input
        val group: Property<String>

        /** The published artifact ID of the shaded jar. */
        @get:Input
        val artifact: Property<String>

        /** The module's version. */
        @get:Input
        val version: Property<String>

        /** The shaded jar. */
        @get:InputFile
        @get:PathSensitive(PathSensitivity.NONE)
        val jar: RegularFileProperty
    }

    /** The modules to check. */
    @get:Nested
    abstract val modules: ListProperty<ModuleJar>

    /** The Maven repository the modules are published to, which must allow anonymous reads. */
    @get:Internal
    abstract val url: Property<String>

    @get:Inject
    internal abstract val objects: ObjectFactory

    /** Add a module to check. */
    fun module(configure: Action<ModuleJar>) {
        modules.add(objects.newInstance(ModuleJar::class.java).also(configure::execute))
    }

    /**
     * Compare every module jar with the published one.
     */
    @TaskAction
    fun check() {
        val published = PublishedArtifacts(url.get())
        val changed = mutableListOf<String>()
        val unclear = mutableListOf<String>()

        for (module in modules.get().sortedBy { it.path.get() }) {
            val version = module.version.get()

            // Carry on after an unclear answer, so every changed module is reported in one run.
            val expected = try {
                published.sha256(module.group.get(), module.artifact.get(), version)
            } catch (e: GradleException) {
                unclear += "${module.path.get()}: ${e.message}"
                continue
            }

            val actual = HexFormat.of()
                .formatHex(MessageDigest.getInstance("SHA-256").digest(module.jar.get().asFile.readBytes()))

            if (expected != null && expected != actual) {
                changed += "${module.path.get()} (moduleVersion $version): published $expected, built $actual"
            }
        }

        val problems = buildList {
            if (changed.isNotEmpty()) {
                add(
                    "These modules differ from the jars already published under the same version. Raise " +
                        "moduleVersion in each one's gradle.properties:\n" + changed.joinToString("\n") { "  $it" }
                )
            }
            if (unclear.isNotEmpty()) {
                add("These modules could not be checked:\n" + unclear.joinToString("\n") { "  $it" })
            }
        }

        if (problems.isNotEmpty()) {
            throw GradleException(problems.joinToString("\n"))
        }
    }
}
