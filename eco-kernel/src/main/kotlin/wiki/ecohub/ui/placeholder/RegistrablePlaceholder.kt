package wiki.ecohub.ui.placeholder

import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Represents a placeholder that can be registered.
 */
interface RegistrablePlaceholder : Placeholder {
    /**
     * Get the plugin that owns the placeholder.
     *
     * @return The plugin.
     */
    override fun getPlugin(): EcoPlugin

    /**
     * Register the placeholder with the [PlaceholderManager].
     *
     * @return This placeholder.
     */
    fun register(): RegistrablePlaceholder {
        PlaceholderManager.registerPlaceholder(this)
        return this
    }

    /**
     * Unregister the placeholder from the [PlaceholderManager].
     */
    fun unregister() {
        PlaceholderManager.unregisterPlaceholder(this)
    }
}
