package wiki.ecohub.core.time.holiday

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The holidays.yml of a plugin, holding its holidays.
 *
 * @param plugin The plugin.
 */
class HolidaysYml(
    plugin: EcoPlugin
): BaseConfig(
    "holidays",
    plugin,
    true,
    ConfigType.YAML
)
