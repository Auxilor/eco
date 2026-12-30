package wiki.ecohub.config

import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.config.file.LoadableConfig
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Default plugin config.yml.
 */
open class ConfigYml : BaseConfig {
    /**
     * Create a new config.yml, removing unused keys on update.
     *
     * @param plugin The plugin.
     */
    constructor(plugin: EcoPlugin) : super("config", plugin, true, ConfigType.YAML)

    /**
     * Create a new config.yml.
     *
     * @param plugin       The plugin.
     * @param removeUnused If unused sections should be removed on update.
     */
    constructor(
        plugin: EcoPlugin,
        removeUnused: Boolean
    ) : super("config", plugin, removeUnused, ConfigType.YAML)

    /**
     * Create a new yaml base config with a custom name, removing unused keys on update.
     *
     * @param plugin The plugin.
     * @param name   The config name (excluding extension).
     */
    constructor(
        plugin: EcoPlugin,
        name: String
    ) : super(name, plugin, true, ConfigType.YAML)

    /**
     * Create a new yaml base config with a custom name.
     *
     * @param plugin       The plugin.
     * @param name         The config name (excluding extension).
     * @param removeUnused If unused sections should be removed on update.
     */
    constructor(
        plugin: EcoPlugin,
        name: String,
        removeUnused: Boolean
    ) : super(name, plugin, removeUnused, ConfigType.YAML)

    /**
     * Create a new config.yml wrapping an already created config.
     *
     * @param handle The config.
     */
    constructor(handle: LoadableConfig) : super(handle)

    /**
     * Get if the plugin is using local storage.
     *
     * @return If the plugin is using local storage.
     */
    open fun isUsingLocalStorage(): Boolean = this.getBool(KEY_USES_LOCAL_STORAGE)

    /**
     * Static members of [ConfigYml].
     */
    companion object {
        /**
         * The key for whether the plugin should use local storage.
         */
        const val KEY_USES_LOCAL_STORAGE = "use-local-storage"
    }
}
