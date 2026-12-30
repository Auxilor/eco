package wiki.ecohub.rules.chain

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The `chains.yml` config.
 *
 * @param plugin The plugin.
 */
class ChainsYml(
    plugin: EcoPlugin
): BaseConfig(
    "chains",
    plugin,
    true,
    ConfigType.YAML
)
