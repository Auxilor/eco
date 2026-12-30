package wiki.ecohub.provider.content

import wiki.ecohub.provider.ExternalProviderService

/**
 * Queries [CustomBlocksProvider]s.
 */
object ExternalCustomBlocksService : ExternalProviderService<CustomBlocksProvider>() {
    /**
     * Register every provider's custom blocks.
     */
    fun registerAllBlocks() {
        providers.forEachSafely { it.registerAllBlocks() }
    }

    /**
     * Register every provider's block providers.
     */
    fun registerProviders() {
        providers.forEachSafely { it.registerProvider() }
    }
}
