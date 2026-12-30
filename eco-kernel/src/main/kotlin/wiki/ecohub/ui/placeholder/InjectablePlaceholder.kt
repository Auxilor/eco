package wiki.ecohub.ui.placeholder

import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Placeholders that can be injected into [PlaceholderInjectable] objects.
 */
interface InjectablePlaceholder : Placeholder {
    /**
     * Get the plugin that owns the placeholder.
     *
     * @return Always null, as injectable placeholders are not owned by a plugin.
     */
    override fun getPlugin(): EcoPlugin? = null
}
