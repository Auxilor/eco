package wiki.ecohub.data.profile.migration

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The plugin's legacy data.yml, kept only as a migration source.
 *
 * @param plugin The plugin.
 */
class DataYml(
    plugin: EcoPlugin
) : BaseConfig(
    "data",
    plugin,
    false,
    ConfigType.YAML,
    false
)
