package wiki.ecohub.config.file

import java.util.Collections

/**
 * A [ConfigHandler] that keeps configs in a list.
 */
open class SimpleConfigHandler : ConfigHandler {
    private val configs: MutableList<LoadableConfig> = Collections.synchronizedList(ArrayList())

    override fun saveAllConfigs() {
        for (config in configs) {
            config.save()
        }
    }

    override fun addConfig(config: LoadableConfig) {
        configs.add(config)
    }

    override fun getConfigs(): List<LoadableConfig> = configs.toList()

    override fun updateConfigs() {
        for (config in configs) {
            when (config) {
                is EcoUpdatableConfig -> config.update()
                is EcoLoadableConfig -> config.reloadFromFile()
            }
        }
    }
}
