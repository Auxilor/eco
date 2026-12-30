package wiki.ecohub.provider.content

import wiki.ecohub.provider.ExternalProviderService

/**
 * Queries [CustomItemsProvider]s.
 */
object ExternalCustomItemsService : ExternalProviderService<CustomItemsProvider>() {
    /**
     * Register every provider's custom items.
     */
    fun registerAllItems() {
        providers.forEachSafely { it.registerAllItems() }
    }

    /**
     * Register every provider's item providers.
     */
    fun registerProviders() {
        providers.forEachSafely { it.registerProvider() }
    }
}
