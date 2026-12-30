package wiki.ecohub.config.file

import wiki.ecohub.config.ConfigType
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.PluginLike

/**
 * Config implementation for configs present in the plugin's base directory (eg config.yml, lang.yml).
 *
 * Automatically updates.
 */
open class BaseConfig : LoadableConfigWrapper {
    /**
     * Create new Base Config.
     *
     * Requires a change to save, see the constructor taking requiresChangeToSave.
     *
     * @param configName   The config name (excluding extension).
     * @param plugin       The plugin or extension.
     * @param removeUnused If unused sections should be removed.
     * @param type         The config type.
     */
    protected constructor(
        configName: String,
        plugin: PluginLike,
        removeUnused: Boolean,
        type: ConfigType
    ) : this(configName, plugin, removeUnused, type, true)

    /**
     * Create new Base Config.
     *
     * @param configName           The config name (excluding extension).
     * @param plugin               The plugin or extension.
     * @param removeUnused         If unused sections should be removed.
     * @param type                 The config type.
     * @param requiresChangeToSave If changes must be applied to save the config.
     */
    protected constructor(
        configName: String,
        plugin: PluginLike,
        removeUnused: Boolean,
        type: ConfigType,
        requiresChangeToSave: Boolean
    ) : super(
        Eco.get().createUpdatableConfig(
            configName,
            plugin,
            "",
            plugin.javaClass,
            removeUnused,
            type,
            requiresChangeToSave
        )
    )

    /**
     * Create new Base Config wrapping an already created config.
     *
     * @param handle The config.
     */
    protected constructor(handle: LoadableConfig) : super(handle)
}
