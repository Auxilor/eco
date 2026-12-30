package wiki.ecohub.ui.placeholder

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The placeholders.yml of a plugin, holding its custom placeholders.
 *
 * @param plugin The plugin.
 */
class PlaceholdersYml(
    plugin: EcoPlugin
): BaseConfig(
    "placeholders",
    plugin,
    true,
    ConfigType.YAML
)

