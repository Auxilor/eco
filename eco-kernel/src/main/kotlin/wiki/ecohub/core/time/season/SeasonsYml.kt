package wiki.ecohub.core.time.season

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The seasons.yml of a plugin, holding its seasons.
 *
 * @param plugin The plugin.
 */
class SeasonsYml(
    plugin: EcoPlugin
): BaseConfig(
    "seasons",
    plugin,
    true,
    ConfigType.YAML
)
