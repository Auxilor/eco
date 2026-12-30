package wiki.ecohub.provider.content

import wiki.ecohub.provider.ServicedProvider

/**
 * Wrapper interface for custom entity providers.
 *
 * Implemented for plugins that add custom entities, such as MythicMobs, so that their
 * entities can be looked up through eco's own entity system.
 *
 * @see ExternalCustomEntitiesService
 */
interface CustomEntitiesProvider : ServicedProvider<CustomEntitiesProvider> {
    /**
     * Register all of this plugin's custom entities into eco.
     *
     * @see Entities
     */
    fun registerAllEntities()

    override val service get() = ExternalCustomEntitiesService
}
