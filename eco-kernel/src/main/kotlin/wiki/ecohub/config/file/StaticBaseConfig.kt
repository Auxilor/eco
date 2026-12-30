package wiki.ecohub.config.file

import wiki.ecohub.config.ConfigType
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.PluginLike

/**
 * Non-updatable config that exists within a plugin jar.
 *
 * Create a new static base config, for configs present in the plugin's base
 * directory (eg config.yml, lang.yml).
 *
 * Does not automatically update.
 *
 * @param configName The name of the config (excluding extension).
 * @param plugin     The plugin.
 * @param type       The config type.
 */
open class StaticBaseConfig protected constructor(
    configName: String,
    plugin: PluginLike,
    type: ConfigType
) : LoadableConfigWrapper(
    Eco.get().createLoadableConfig(
        configName,
        plugin,
        "",
        plugin.javaClass,
        type,
        true
    )
)
