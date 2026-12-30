package wiki.ecohub.config.category

import wiki.ecohub.config.Config
import wiki.ecohub.config.LegacyLocation
import wiki.ecohub.config.readConfig
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.Registry
import wiki.ecohub.util.attempt
import java.util.logging.Level
import java.util.zip.ZipFile

private const val DEFAULT_LOAD_WEIGHT = 100

/**
 * A category of configs, for example enchants, or sets, or skills.
 */
abstract class NativeConfigCategory(
    /**
     * The directory, under the data folder, that holds the configs.
     */
    val directory: String,
    /**
     * The category ID.
     */
    val id: String = directory
) {
    /**
     * The legacy single-file location of the configs, or null if there is none.
     */
    open val legacyLocation: LegacyLocation? = null

    /**
     * If configs in this category are loaded in preloading.
     */
    open val shouldPreload = false

    /**
     * Clear all configs.
     */
    abstract fun clear(plugin: EcoPlugin)

    /**
     * Accept a config found in the directory (e.g. load it).
     */
    abstract fun acceptConfig(plugin: EcoPlugin, id: String, config: Config)

    /**
     * Run before reloading.
     */
    open fun beforeReload(plugin: EcoPlugin) {
    }

    /**
     * Run after reloading.
     */
    open fun afterReload(plugin: EcoPlugin) {
    }

    /**
     * Accept a config in preloading.
     */
    open fun acceptPreloadConfig(plugin: EcoPlugin, id: String, config: Config) {
        acceptConfig(plugin, id, config)
    }

    /**
     * Clear and reload every config in the category.
     *
     * Configs are loaded by `load-weight`, then ID. A config whose ID is invalid is skipped with a warning.
     *
     * @param plugin The plugin.
     * @param preload If the configs are loaded in preloading.
     */
    fun reload(plugin: EcoPlugin, preload: Boolean = false) {
        withLogs(plugin, "before reload") { this.beforeReload(plugin) }

        withLogs(plugin, "clear") {
            this.clear(plugin)
        }

        for (config in this.fetchConfigs(plugin)) {
            if (!Registry.isValidID(config.id)) {
                plugin.logger.warning(
                    "Skipping $id config '${config.id}': IDs may only contain lowercase letters, " +
                        "numbers and underscores (a-z, 0-9, _), so rename the file."
                )
                continue
            }

            withLogs(plugin, "loading config ${config.id}") {
                if (preload) {
                    this.acceptPreloadConfig(plugin, config.id, config.config)
                } else {
                    this.acceptConfig(plugin, config.id, config.config)
                }
            }
        }

        val legacy = this.legacyLocation
        if (legacy != null) {
            for (config in legacy.getConfig(plugin).getSubsections(legacy.section)) {
                val identified = IdentifiedConfig(config, config.getString("id"))

                withLogs(plugin, "loading legacy config ${identified.id}") {
                    this.acceptConfig(plugin, identified.id, identified.config)
                }
            }
        }

        withLogs(plugin, "after reload") { this.afterReload(plugin) }
    }

    /**
     * Copy the default configs from the jar.
     *
     * Every config is copied if the directory does not exist; configs whose name starts with `_` are always copied.
     *
     * @param plugin The plugin.
     */
    fun copyConfigs(plugin: EcoPlugin) {
        val folder = plugin.dataFolder.resolve(this.directory)
        val configNames = getDefaultConfigNames(plugin)

        if (!folder.exists()) {
            configNames.forEach { configName ->
                FoundConfig(name = configName, directory = this.directory, plugin).copy()
            }
        }

        configNames.filter { it.startsWith("_") }.forEach { configName ->
            FoundConfig(name = configName, directory = this.directory, plugin).copy()
        }
    }

    private fun withLogs(plugin: EcoPlugin, position: String, block: () -> Unit) {
        attempt {
            block()
        }.onFailure { e ->
            plugin.logger.log(Level.WARNING, "Exception loading $id at $position!", e)
        }
    }

    // Implementation notes:
    // - `} catch (_: Exception)`: Sometimes, ZipFile likes to completely fail. No idea why, but here's the 'solution'!
    private fun getDefaultConfigNames(plugin: EcoPlugin): Collection<String> {
        val files = mutableListOf<String>()

        try {
            ZipFile(plugin.file).use { zipFile ->
                zipFile.entries().asSequence()
                    .filter { it.name.startsWith("${this.directory}/") }
                    .mapTo(files) { it.name.removePrefix("${this.directory}/") }
            }
        } catch (_: Exception) {
        }

        return files.filter { it.endsWith(".yml") }.map { it.removeSuffix(".yml") }
    }

    private fun fetchConfigs(plugin: EcoPlugin): List<IdentifiedConfig> {
        val directories = listOf(directory) + legacyLocation?.alternativeDirectories.orEmpty()

        return directories.flatMap { fetchConfigs(plugin, it) }
            .toSet()
            .sortedBy { it.id }
            .sortedBy { it.config.getInt("load-weight", DEFAULT_LOAD_WEIGHT) }
    }

    private fun fetchConfigs(plugin: EcoPlugin, directory: String): Set<IdentifiedConfig> {
        return plugin.dataFolder.resolve(directory)
            .walk()
            .filter { it.isFile && it.name.endsWith(".yml") && !it.nameWithoutExtension.startsWith("_") }
            .map { file ->
                IdentifiedConfig(file.readConfig(), file.nameWithoutExtension)
            }
            .toSet()
    }
}
