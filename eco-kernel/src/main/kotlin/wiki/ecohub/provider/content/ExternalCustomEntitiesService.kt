package wiki.ecohub.provider.content

import wiki.ecohub.provider.ExternalProviderService

/**
 * Queries [CustomEntitiesProvider]s.
 */
object ExternalCustomEntitiesService : ExternalProviderService<CustomEntitiesProvider>() {
    /**
     * Register every provider's custom entities.
     */
    fun registerAllEntities() {
        providers.forEachSafely { it.registerAllEntities() }
    }
}
