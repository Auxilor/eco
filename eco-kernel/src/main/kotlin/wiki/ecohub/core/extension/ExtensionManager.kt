package wiki.ecohub.core.extension

import wiki.ecohub.rules.DisabledComponents
import wiki.ecohub.core.Eco
import wiki.ecohub.core.Version
import wiki.ecohub.core.plugin.EcoPlugin
import java.io.File
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Level

/**
 * Loads a plugin's extensions and runs their lifecycle.
 *
 * Every jar in the directory is an extension. A jar that fails to load is logged and
 * skipped, along with the extensions depending on it, and never affects the others. The
 * directory is not created automatically, so a plugin with no extensions leaves no trace.
 *
 * @param plugin    The owning plugin.
 * @property directory The directory holding the extension jars and their data folders.
 * @param kind      What the jars are called in log messages, such as "extension" or "module".
 */
class ExtensionManager internal constructor(
    private val plugin: EcoPlugin,
    internal val directory: File,
    private val kind: String = "extension"
) {
    private val kindTitle = kind.replaceFirstChar { it.uppercase() }

    private class Candidate(val jar: File, val manifest: ExtensionManifest)

    /**
     * The running extensions by ID, with each one after the extensions it depends on.
     */
    private val extensions: MutableMap<String, Extension> = Collections.synchronizedMap(LinkedHashMap())

    private val classLoaders: MutableMap<String, ExtensionClassLoader> = ConcurrentHashMap()

    private val rejected: MutableSet<String> = ConcurrentHashMap.newKeySet()

    private val subcommands = ExtensionSubcommands(plugin)

    /**
     * Why each extension that is not running did not load or was stopped, by ID.
     */
    private val failures: MutableMap<String, String> = ConcurrentHashMap()

    /**
     * The running extensions, with each one after the extensions it depends on.
     */
    val loaded: List<Extension>
        get() = extensions.values.toList()

    /**
     * Get a running extension.
     *
     * @param id The ID.
     * @return The extension, or null if it is not running.
     */
    operator fun get(id: String): Extension? = extensions[id]

    /**
     * Why an extension is not running: why it was rejected, failed to load, was stopped or was
     * never installed.
     *
     * @param id The ID.
     * @return The reason, or null if none was recorded.
     */
    internal fun failureReason(id: String): String? = failures[id]

    /**
     * Record why an extension was never put in the directory, such as a bundled module whose
     * SHA-256 is not verified, so the extensions depending on it can log the cause.
     *
     * @param id     The ID.
     * @param reason Why it is unavailable.
     */
    internal fun markUnavailable(id: String, reason: String) {
        failures[id] = reason
    }

    /**
     * Creates the class loader of every jar in the directory and shares its classes with
     * other plugins, without running any extension code.
     *
     * Plugins can use module classes as soon as they are created, which is before any
     * plugin's onLoad. Called while the owning plugin is created, so the classes are there
     * in time; [load] then reuses these class loaders.
     */
    internal fun prepareClassLoaders() {
        val candidates = readCandidates()

        for (id in candidates.keys) {
            prepareClassLoader(id, candidates, emptyList())
        }
    }

    /** Loads every jar in the directory, each after the extensions it depends on. */
    internal fun load() {
        if (kind == "extension" && !customExtensionsEnabled()) {
            skipCustomExtensions()
            return
        }

        val candidates = readCandidates()

        for (id in candidates.keys) {
            instantiate(id, candidates, emptyList())
        }

        if (extensions.isNotEmpty()) {
            plugin.logger.info(
                "Loaded ${kind}s (${extensions.size}): " +
                    extensions.values.joinToString(", ") { "${it.manifest.id} v${it.manifest.version}" }
            )
        }
    }

    /** Enables every loaded extension, stopping any that fails. */
    internal fun enable() = runStage("enable") {
        check(plugin.externalProviderManager.load(this)) { "could not be loaded as an external provider" }
        handleEnable()
        subcommands.add(this, "$kindTitle ${manifest.id}")
    }

    /** Runs every loaded extension's after load hook, stopping any that fails. */
    internal fun afterLoad() = runStage("after load") { handleAfterLoad() }

    /** Reloads every loaded extension, stopping any that fails. */
    internal fun reload() = runStage("reload") { handleReload() }

    /** Runs every loaded extension's create tasks hook, stopping any that fails. */
    internal fun createTasks() = runStage("create tasks") { createTasks() }

    /** Disables every loaded extension, in reverse load order. */
    internal fun disable() {
        loaded.asReversed().forEach { extension ->
            subcommands.remove(extension)
            runHook(extension, "disable") { handleDisable() }
            plugin.externalProviderManager.unload(extension)
        }

        extensions.clear()
    }

    /**
     * Separate from [disable], as the listeners and tasks of an extension have to be gone
     * before the classes they may lazily load become unreachable.
     */
    internal fun close() {
        classLoaders.values.forEach(::closeQuietly)
        classLoaders.clear()
    }

    /**
     * Run a stage on every running extension, dependencies first.
     *
     * An extension whose hook throws is stopped, and so is every extension depending on it,
     * so nothing keeps running half set up. Dependencies always come first, so a dependency
     * has stopped before any dependent reaches the stage.
     */
    private fun runStage(stage: String, hook: Extension.() -> Unit) {
        for (extension in loaded) {
            val stoppedDependency = extension.manifest.depends.firstOrNull { it !in extensions }
            if (stoppedDependency != null) {
                stop(extension, "dependency $stoppedDependency stopped")
                continue
            }

            runHook(extension, stage, hook).onFailure {
                stop(extension, "failed on $stage")
            }
        }
    }

    /**
     * Stop a running extension, giving it the chance to release what it set up since
     * [Extension.handleLoad].
     */
    private fun stop(extension: Extension, reason: String) {
        plugin.logger.severe("$kindTitle ${extension.manifest.id} stopped: $reason")
        failures[extension.manifest.id] = "stopped: $reason"
        if (kind == "module") {
            DisabledComponents.moduleStopped(extension.manifest.id)
        }
        subcommands.remove(extension)
        runHook(extension, "disable") { handleDisable() }
        plugin.externalProviderManager.unload(extension)
        extensions.remove(extension.manifest.id)
    }

    private fun closeQuietly(classLoader: ExtensionClassLoader) {
        ExtensionClassLoaders.current.unregister(classLoader)
        runCatching { classLoader.close() }.onFailure {
            plugin.logger.log(Level.WARNING, "Could not close the class loader of a $kind", it)
        }
    }

    /**
     * Custom extensions (jars dropped into a plugin's extensions folder) run unchecked with full
     * access to the server, so they only load when `extensions.enabled` is on in eco's config.
     */
    private fun customExtensionsEnabled(): Boolean =
        Eco.get().getEcoPlugin().configYml.getBoolOrNull("extensions.enabled") == true

    private fun skipCustomExtensions() {
        val jars = jarFiles()
        if (jars.isEmpty()) {
            return
        }

        plugin.logger.warning(
            "Skipping ${jars.size} custom ${kind}(s) in ${directory.path}: ${jars.joinToString { it.name }}. " +
                "Custom extensions are disabled; set extensions.enabled to true in eco's config.yml to load them."
        )
    }

    private fun jarFiles(): List<File> =
        directory.listFiles { file -> file.isFile && file.extension.equals("jar", ignoreCase = true) }
            ?.sortedBy { it.name }
            .orEmpty()

    private fun readCandidates(): Map<String, Candidate> {
        val jars = jarFiles()

        val candidates = LinkedHashMap<String, Candidate>()

        for (jar in jars) {
            val manifest = readManifestOrNull(jar)
            val duplicate = manifest?.let { candidates[it.id] }

            if (duplicate != null) {
                plugin.logger.severe(
                    "Skipping $kind ${jar.name}: ${duplicate.jar.name} already uses the id ${manifest.id}"
                )
            } else if (manifest != null) {
                candidates[manifest.id] = Candidate(jar, manifest)
            }
        }

        return candidates
    }

    private fun readManifestOrNull(jar: File): ExtensionManifest? =
        runCatching { ExtensionManifest.read(jar) }
            .onFailure { plugin.logger.severe("Could not read $kind ${jar.name}: ${it.message.orEmpty()}") }
            .getOrNull()

    /**
     * Load one extension.
     *
     * On failure only its own class loader is closed: nothing depends on it yet, as dependents only load
     * after it succeeds.
     */
    private fun instantiate(id: String, candidates: Map<String, Candidate>, chain: List<String>): Boolean {
        if (id in extensions) {
            return true
        }

        if (id in rejected) {
            return false
        }

        val candidate = candidates.getValue(id)
        val path = chain + id

        val problem = candidate.manifest.depends.firstNotNullOfOrNull { dependencyProblem(it, candidates, path) }
        if (problem != null) {
            return reject(id, problem)
        }

        val softLoaded = candidate.manifest.softDepends.filter { loadSoftDependency(id, it, candidates, path) }

        val minimumVersion = candidate.manifest.minimumPluginVersion
        if (minimumVersion != null && !pluginVersion().isAtLeast(minimumVersion)) {
            return reject(id, "requires ${plugin.name} $minimumVersion or newer")
        }

        val dependencyLoaders = (candidate.manifest.depends + softLoaded).map { classLoaders.getValue(it) }
        val classLoader = classLoaders.getOrPut(id) {
            ExtensionClassLoaders.current.create(candidate.jar, dependencyLoaders, plugin)
        }

        return create(id, candidate, classLoader)
    }

    private fun dependencyProblem(dependency: String, candidates: Map<String, Candidate>, path: List<String>): String? =
        when {
            dependency in path -> "circular dependency on $dependency"
            dependency !in candidates -> "missing dependency $dependency" + causeOf(dependency)
            !instantiate(dependency, candidates, path) -> "dependency $dependency failed to load" + causeOf(dependency)
            else -> null
        }

    /**
     * Load a dependency the extension can work without, logging why if it does not load.
     *
     * @return If it loaded.
     */
    private fun loadSoftDependency(
        id: String,
        dependency: String,
        candidates: Map<String, Candidate>,
        path: List<String>
    ): Boolean {
        val problem = when {
            dependency in path -> "circular dependency"
            dependency !in candidates -> failures[dependency] ?: "not installed"
            !instantiate(dependency, candidates, path) -> failures[dependency] ?: "failed to load"
            else -> null
        }

        if (problem != null) {
            plugin.logger.warning("$kindTitle $id: optional $kind $dependency did not load ($problem), continuing without it")
        }

        return problem == null
    }

    private fun create(id: String, candidate: Candidate, classLoader: ExtensionClassLoader): Boolean = runCatching {
        val context = ExtensionContext(
            plugin = plugin,
            manifest = candidate.manifest,
            jar = candidate.jar,
            dataFolder = File(directory, id)
        )
        val extension = classLoader.loadClass(candidate.manifest.main)
            .asSubclass(Extension::class.java)
            .getConstructor(ExtensionContext::class.java)
            .newInstance(context)

        extension.handleLoad()
        extensions[id] = extension
    }.onFailure { exception ->
        plugin.logger.log(Level.SEVERE, "$kindTitle $id failed to load", exception)
        rejected.add(id)
        failures[id] = "failed to load: ${exception.message.orEmpty()}"
        classLoaders.remove(id)?.let(::closeQuietly)
    }.isSuccess

    private fun prepareClassLoader(id: String, candidates: Map<String, Candidate>, chain: List<String>): Boolean {
        val candidate = candidates[id]
        if (id in classLoaders || candidate == null) {
            return id in classLoaders
        }

        val path = chain + id
        val minimumVersion = candidate.manifest.minimumPluginVersion
        val canLoad = id !in chain &&
            (minimumVersion == null || pluginVersion().isAtLeast(minimumVersion)) &&
            candidate.manifest.depends.all { prepareClassLoader(it, candidates, path) }

        if (canLoad) {
            val softDependencies = candidate.manifest.softDepends.filter { prepareClassLoader(it, candidates, path) }

            classLoaders[id] = ExtensionClassLoaders.current.create(
                candidate.jar,
                (candidate.manifest.depends + softDependencies).map { classLoaders.getValue(it) },
                plugin
            )
        }

        return canLoad
    }

    private fun reject(id: String, reason: String): Boolean {
        plugin.logger.severe("$kindTitle $id not loaded: $reason")
        classLoaders.remove(id)?.let(::closeQuietly)
        rejected.add(id)
        failures[id] = reason
        return false
    }

    private fun causeOf(id: String): String = failures[id]?.let { " ($it)" }.orEmpty()

    @Suppress("DEPRECATION")
    private fun pluginVersion() = Version(plugin.description.version)

    private fun runHook(extension: Extension, stage: String, hook: Extension.() -> Unit): Result<Unit> =
        runCatching { extension.hook() }.onFailure {
            plugin.logger.log(Level.SEVERE, "$kindTitle ${extension.manifest.id} failed on $stage", it)
        }
}
