package wiki.ecohub.gradle.modules

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.file.FileCollection
import org.gradle.api.provider.Provider
import org.gradle.jvm.tasks.Jar
import java.io.File
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** The folder eco's ModulesManager reads bundled modules from. */
private const val BUNDLE_FOLDER = "modules"

private const val ECO_GROUP = "wiki.ecohub"

private const val MODULES_GROUP = "wiki.ecohub.modules"

/**
 * Compiles an eco plugin against eco and the eco modules it uses, and bundles the shaded module
 * jars under `modules/` in its `shadowJar` for eco to install.
 *
 * Module jars are added after shadow has run, so they are never relocated or unpacked and keep
 * the SHA-256 verified on EcoHub.
 */
class EcoModulesPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create("ecoModules", EcoModulesExtension::class.java).apply {
            ecoVersion.convention(project.providers.gradleProperty("eco-version"))
            bundle.convention(project == project.rootProject)
        }

        project.pluginManager.withPlugin("java") {
            for (name in listOf("compileOnly", "testImplementation")) {
                project.configurations.named(name) {
                    addEcoDependencies(project, extension, moduleSuffix = "")
                }
            }
        }

        val bundled = project.configurations.create("ecoModuleBundle") {
            isCanBeConsumed = false
            isCanBeResolved = true
            description = "The shaded eco module jars bundled in the plugin jar."
            addEcoDependencies(project, extension, moduleSuffix = "-module", withEco = false)
        }

        project.pluginManager.withPlugin("com.gradleup.shadow") {
            project.tasks.named("shadowJar", Jar::class.java) {
                val modules: FileCollection = bundled
                val shouldBundle: Provider<Boolean> = extension.bundle
                inputs.files(modules).withPropertyName("ecoModules")
                inputs.property("ecoModulesBundled", shouldBundle)

                doLast {
                    if (shouldBundle.get()) {
                        bundleModules(archiveFile.get().asFile, modules.files)
                    }
                }
            }
        }
    }

    private fun Configuration.addEcoDependencies(
        project: Project,
        extension: EcoModulesExtension,
        moduleSuffix: String,
        withEco: Boolean = true
    ) {
        val dependencies = project.dependencies

        this.dependencies.addLater(extension.ecoVersion.map { dependencies.platform("$ECO_GROUP:eco-bom:$it") })

        if (withEco) {
            this.dependencies.add(dependencies.create("$ECO_GROUP:eco"))
        }

        this.dependencies.addAllLater(
            extension.modules.map { ids -> ids.map { dependencies.create("$MODULES_GROUP:$it$moduleSuffix") } }
        )
    }

    private fun bundleModules(archive: File, modules: Set<File>) {
        FileSystems.newFileSystem(archive.toPath()).use { zip ->
            val folder = zip.getPath(BUNDLE_FOLDER)
            Files.createDirectories(folder)

            for (module in modules.sortedBy { it.name }) {
                Files.copy(module.toPath(), folder.resolve(module.name), StandardCopyOption.REPLACE_EXISTING)
            }
        }
    }
}
