package wiki.ecohub.config.file

import wiki.ecohub.core.plugin.PluginLike

/**
 * Every [PluginLike] has a config handler.
 *
 * Handles updating and saving configs.
 */
interface ConfigHandler {
    /**
     * Invoke all update methods.
     */
    @Deprecated("Part of the reflective reload system that has been removed; this does nothing. Use updateConfigs() instead.")
    fun callUpdate() {
    }

    /**
     * Save all registered configs to disk.
     */
    fun saveAllConfigs()

    /**
     * Update all registered configs.
     *
     * Updatable configs are updated against their defaults; other loadable configs
     * are simply reloaded from file.
     */
    fun updateConfigs()

    /**
     * Register a config to be saved and updated by this handler.
     *
     * @param config The config.
     */
    fun addConfig(config: LoadableConfig)

    /**
     * Get every config added with [addConfig].
     *
     * @return The configs, in the order they were added.
     */
    fun getConfigs(): List<LoadableConfig> = emptyList()
}
