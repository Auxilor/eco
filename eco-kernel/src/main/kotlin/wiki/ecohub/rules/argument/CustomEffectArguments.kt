package wiki.ecohub.rules.argument

import wiki.ecohub.config.Config
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.Registry

/**
 * The config category that loads custom arguments from `arguments`.
 */
object CustomEffectArguments : NativeConfigCategory("arguments") {
    private val registry = Registry<CustomEffectArgument>()

    override fun clear(plugin: EcoPlugin) {
        registry.clear()
    }

    override fun acceptConfig(plugin: EcoPlugin, id: String, config: Config) {
        registry.register(CustomEffectArgument(id, config, plugin))
    }

    /**
     * Get a custom argument by ID.
     *
     * @param id The ID.
     * @return The custom argument, or null if none has that ID.
     */
    operator fun get(id: String): CustomEffectArgument? = registry[id]
}
