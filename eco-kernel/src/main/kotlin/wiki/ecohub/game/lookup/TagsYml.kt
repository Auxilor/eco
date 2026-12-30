package wiki.ecohub.game.lookup

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The plugin's tags.yml, where custom item, block and entity tags are defined.
 *
 * @param plugin The plugin.
 */
class TagsYml(
    plugin: EcoPlugin
): BaseConfig(
    "tags",
    plugin,
    true,
    ConfigType.YAML
)
