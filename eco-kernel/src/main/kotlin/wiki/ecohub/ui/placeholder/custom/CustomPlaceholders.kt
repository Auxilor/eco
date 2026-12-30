package wiki.ecohub.ui.placeholder.custom

import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.Registry

/**
 * The registry of custom placeholders.
 */
object CustomPlaceholders : Registry<CustomPlaceholder>() {
    /**
     * Load a custom placeholder from config and register it.
     *
     * A config with `value` makes a [SimpleCustomPlaceholder]; one with `values` makes a [ConditionalCustomPlaceholder].
     *
     * @param config The placeholder config, holding `id`.
     * @param plugin The plugin.
     */
    fun load(config: Config, plugin: EcoPlugin) {
        if (config.has("value")) {
            register(SimpleCustomPlaceholder(id = config.getString("id"), expression = config.getString("value"), plugin))
        }

        if (config.has("values")) {
            register(ConditionalCustomPlaceholder(config.getString("id"), config, plugin))
        }
    }
}
