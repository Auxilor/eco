package wiki.ecohub.core

import org.bukkit.configuration.ConfigurationSection
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.LoadableConfig
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.PluginLike

/**
 * Creates configs.
 */
interface EcoConfigApi {
    /**
     * Updatable config.
     *
     * @param configName            The name of the config.
     * @param plugin                The plugin.
     * @param subDirectoryPath      The subdirectory path.
     * @param source                The class that owns the resource.
     * @param removeUnused          Whether keys not present in the default config should be removed on update.
     * @param type                  The config type.
     * @param requiresChangesToSave If the config must be changed in order to save the config.
     * @param updateBlacklist       Substring of keys to not add/remove keys for.
     * @return The config implementation.
     */
    fun createUpdatableConfig(
        configName: String,
        plugin: PluginLike,
        subDirectoryPath: String,
        source: Class<*>,
        removeUnused: Boolean,
        type: ConfigType,
        requiresChangesToSave: Boolean,
        vararg updateBlacklist: String
    ): LoadableConfig

    /**
     * Create the lang config for a plugin, selecting the language set in eco's config.yml.
     *
     * @param plugin The plugin.
     * @return The config implementation.
     */
    fun createLangConfig(plugin: EcoPlugin): LoadableConfig

    /**
     * Loadable config.
     *
     * @param configName            The name of the config.
     * @param plugin                The plugin.
     * @param subDirectoryPath      The subdirectory path.
     * @param source                The class that owns the resource.
     * @param type                  The config type.
     * @param requiresChangesToSave If the config must be changed in order to save the config.
     * @return The config implementation.
     */
    fun createLoadableConfig(
        configName: String,
        plugin: PluginLike,
        subDirectoryPath: String,
        source: Class<*>,
        type: ConfigType,
        requiresChangesToSave: Boolean
    ): LoadableConfig

    /**
     * Create config.
     *
     * @param config The handle.
     * @return The config implementation.
     */
    fun wrapConfigurationSection(config: ConfigurationSection): Config

    /**
     * Create config.
     *
     * @param values The values.
     * @param type   The config type.
     * @return The config implementation.
     */
    fun createConfig(values: Map<String, Any?>, type: ConfigType): Config

    /**
     * Create config.
     *
     * @param contents The file contents.
     * @param type     The type.
     * @return The config implementation.
     */
    fun createConfig(contents: String, type: ConfigType): Config
}
