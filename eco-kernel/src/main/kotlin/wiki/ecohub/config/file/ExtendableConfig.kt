package wiki.ecohub.config.file

import wiki.ecohub.config.ConfigType
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.PluginLike

/**
 * Config implementation for configs present in one of two places:
 * - Plugin base directory (eg config.yml, lang.json)
 * - Other extension's configs
 *
 * Automatically updates.
 *
 * Create a new extendable config.
 *
 * @param configName       The name of the config (excluding extension).
 * @param removeUnused     Whether keys not present in the default config should be removed on update.
 * @param plugin           The plugin.
 * @param source           The class that owns the resource.
 * @param subDirectoryPath The subdirectory path, relative to the plugin's data folder.
 * @param type             The config type.
 * @param updateBlacklist  Substrings of keys to not add/remove keys for.
 */
open class ExtendableConfig protected constructor(
    configName: String,
    removeUnused: Boolean,
    plugin: PluginLike,
    source: Class<*>,
    subDirectoryPath: String,
    type: ConfigType,
    vararg updateBlacklist: String
) : LoadableConfigWrapper(
    Eco.get().createUpdatableConfig(
        configName,
        plugin,
        subDirectoryPath,
        source,
        removeUnused,
        type,
        true,
        *updateBlacklist
    )
)
