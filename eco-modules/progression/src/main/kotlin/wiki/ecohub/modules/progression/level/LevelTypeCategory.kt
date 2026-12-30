package wiki.ecohub.modules.progression.level

import wiki.ecohub.config.Config
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The `levels` config category, registering a [ConfiguredLevelType] for each config.
 */
object LevelTypeCategory : NativeConfigCategory("levels") {
    override fun clear(plugin: EcoPlugin) {
        LevelTypes.clear()
    }

    override fun acceptConfig(plugin: EcoPlugin, id: String, config: Config) {
        LevelTypes.register(ConfiguredLevelType(id, config, plugin))
    }
}
