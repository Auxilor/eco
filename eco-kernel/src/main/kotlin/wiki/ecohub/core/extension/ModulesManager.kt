package wiki.ecohub.core.extension

import wiki.ecohub.core.Version
import wiki.ecohub.core.plugin.EcoPlugin
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.Locale
import java.util.jar.JarFile
import java.util.jar.JarInputStream
import java.util.logging.Level

/**
 * Moves the modules bundled inside eco plugins into eco's modules directory, so that eco
 * loads them.
 *
 * A plugin bundles a module by putting its jar under `modules/` in the plugin jar. When
 * several plugins bundle the same module, only the newest version is used, and an older
 * copy already in the directory is replaced by it.
 *
 * Bundled jars are checked against the SHA-256 hashes listed on EcoHub, as set by the
 * `modules` section of eco's config:
 * - `require-verified-shas` (default true): an unverified jar is skipped with an error.
 * - `allow-custom-modules` (default false): an unverified jar loads as a custom module.
 * - `verify-shas` (default true): when off, and `require-verified-shas` is off, no jar is checked.
 *
 * Must run before the modules of [plugin] load.
 *
 * @param plugin    The eco plugin.
 * @param directory The directory the bundled jars are moved to.
 * @param verifiedModules The lookup of the hashes bundled jars are checked against.
 */
class ModulesManager internal constructor(
    private val plugin: EcoPlugin,
    private val directory: File,
    private val verifiedModules: VerifiedModules
) {
    private class InstalledJar(val file: File, val manifest: ExtensionManifest)

    /**
     * @param plugin The eco plugin, whose modules directory receives the bundled jars.
     */
    constructor(plugin: EcoPlugin) : this(
        plugin,
        plugin.modules.directory,
        VerifiedModules(plugin.logger, File(plugin.dataFolder, VerifiedModules.CACHE_FILE))
    )

    /**
     * Move the modules bundled in every plugin jar in the server's plugins folder into the
     * directory.
     *
     * Reads the jar files rather than the loaded plugins, so it can run while eco is being
     * created, before any other plugin is: the module classes then exist before a plugin
     * that uses them is created.
     */
    fun load() {
        val config = plugin.configYml
        val requireVerifiedShas = config.getBoolOrNull("modules.require-verified-shas") != false

        val pluginJars = plugin.file.parentFile
            ?.listFiles { file -> file.isFile && file.extension.equals("jar", ignoreCase = true) }
            ?.sortedBy { it.name }
            .orEmpty()

        loadFrom(
            jars = pluginJars,
            verifyShas = config.getBoolOrNull("modules.verify-shas") != false || requireVerifiedShas,
            requireVerifiedShas = requireVerifiedShas,
            allowCustomModules = config.getBool("modules.allow-custom-modules"),
            verifiedShas = verifiedModules::fetch
        )
    }

    /**
     * Loads the modules [plugins] ask for.
     *
     * @param plugins The plugins whose modules are loaded.
     * @param verifyShas If module jars are checked against [verifiedShas].
     * @param requireVerifiedShas If a module jar that fails the check is always skipped.
     * @param allowCustomModules If a module jar that fails the check loads anyway, as a custom module.
     * @param verifiedShas The SHA-256 hashes of the verified module jars.
     */
    internal fun load(
        plugins: List<EcoPlugin>,
        verifyShas: Boolean,
        requireVerifiedShas: Boolean,
        allowCustomModules: Boolean,
        verifiedShas: Set<String>
    ) = loadFrom(plugins.map { it.file }, verifyShas, requireVerifiedShas, allowCustomModules) { verifiedShas }

    private fun loadFrom(
        jars: List<File>,
        verifyShas: Boolean,
        requireVerifiedShas: Boolean,
        allowCustomModules: Boolean,
        verifiedShas: () -> Set<String>
    ) {
        var jarsToLoad = getModulesToLoad(jars.flatMap(::bundledIn))

        if (verifyShas && jarsToLoad.isNotEmpty()) {
            jarsToLoad = verifyShas(
                jars = jarsToLoad,
                verifiedShas = verifiedShas(),
                requireVerified = requireVerifiedShas,
                allowCustom = allowCustomModules
            )
        }

        installToModulesDirectory(jarsToLoad)
    }

    private fun bundledIn(pluginJar: File): List<ModuleJar> = runCatching {
        JarFile(pluginJar).use { jarFile ->
            jarFile.entries().asSequence()
                .filter { !it.isDirectory && it.name.startsWith(BUNDLE_FOLDER) && it.name.endsWith(".jar", ignoreCase = true) }
                .mapNotNull { entry ->
                    runCatching {
                        val bytes = jarFile.getInputStream(entry).use { it.readBytes() }
                        val manifest = readManifest(bytes)

                        ModuleJar(
                            name = manifest.id,
                            sha = sha256(bytes),
                            version = manifest.version,
                            location = entry.name,
                            source = pluginJar
                        )
                    }.onFailure {
                        plugin.logger.severe("Could not read bundled module ${entry.name} in ${pluginJar.name}: ${it.message.orEmpty()}")
                    }.getOrNull()
                }
                .toList()
        }
    }.getOrElse { exception ->
        plugin.logger.log(Level.SEVERE, "Could not read the bundled modules of ${pluginJar.name}", exception)
        emptyList()
    }

    private fun getModulesToLoad(bundled: List<ModuleJar>): List<ModuleJar> =
        bundled
            .groupBy { it.name }
            .values
            .map { jars -> jars.maxBy { Version(it.version) } }

    private fun verifyShas(
        jars: List<ModuleJar>,
        verifiedShas: Set<String>,
        requireVerified: Boolean,
        allowCustom: Boolean
    ): List<ModuleJar> = jars.filter { jar ->
        when {
            jar.sha in verifiedShas -> {
                true
            }

            requireVerified -> {
                plugin.logger.severe("Skipping bundled module $jar from ${jar.source.name}: its SHA-256 is not verified")
                plugin.modules.markUnavailable(id = jar.name, reason = "SHA-256 not verified")
                false
            }

            allowCustom -> {
                plugin.logger.info("Loading unverified bundled module $jar from ${jar.source.name} as a custom module")
                true
            }

            else -> {
                plugin.logger.info("Skipping unverified bundled module $jar from ${jar.source.name}: custom modules are not allowed")
                plugin.modules.markUnavailable(id = jar.name, reason = "SHA-256 not verified and custom modules are not allowed")
                false
            }
        }
    }

    /**
     * Copy each jar into the directory, unless the directory already has the same or a newer
     * version of it. Older copies are deleted, so a module is never there twice.
     */
    private fun installToModulesDirectory(jars: List<ModuleJar>) {
        if (jars.isEmpty()) {
            return
        }

        directory.mkdirs()

        val installed = installedModules()

        for (jar in jars) {
            val existing = installed[jar.name].orEmpty()
            if (existing.any { Version(it.manifest.version) >= Version(jar.version) }) {
                continue
            }

            runCatching {
                val target = File(directory, "${jar.name}-${jar.version}.jar")

                JarFile(jar.source).use { jarFile ->
                    jarFile.getInputStream(jarFile.getJarEntry(jar.location)).use {
                        Files.copy(it, target.toPath(), StandardCopyOption.REPLACE_EXISTING)
                    }
                }

                existing.filter { it.file != target }.forEach { Files.deleteIfExists(it.file.toPath()) }

                plugin.logger.info("Installed bundled module $jar from ${jar.source.name}")
            }.onFailure {
                plugin.logger.log(Level.SEVERE, "Could not install bundled module $jar from ${jar.source.name}", it)
            }
        }
    }

    private fun installedModules(): Map<String, List<InstalledJar>> =
        directory.listFiles { file -> file.isFile && file.extension.equals("jar", ignoreCase = true) }
            .orEmpty()
            .mapNotNull { jar -> runCatching { InstalledJar(jar, ExtensionManifest.read(jar)) }.getOrNull() }
            .groupBy { it.manifest.id }

    private fun readManifest(jar: ByteArray): ExtensionManifest = JarInputStream(ByteArrayInputStream(jar)).use { stream ->
        generateSequence { stream.nextJarEntry }
            .firstOrNull { it.name == ExtensionManifest.FILE_NAME }
            ?.let { ExtensionManifest.parse(stream) }
            ?: throw InvalidExtensionException("Missing ${ExtensionManifest.FILE_NAME}")
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(Locale.ROOT, it) }

    private companion object {
        private const val BUNDLE_FOLDER = "modules/"
    }
}
