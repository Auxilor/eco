package wiki.ecohub.core.command

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The commands.yml of a plugin, holding its custom commands.
 *
 * @param plugin The plugin.
 */
class CommandsYml(
    plugin: EcoPlugin
): BaseConfig(
    "commands",
    plugin,
    true,
    ConfigType.YAML
)

