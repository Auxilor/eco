package wiki.ecohub.provider.content

import wiki.ecohub.provider.ServicedProvider

/**
 * Wrapper interface for custom block providers.
 *
 * Implemented for plugins that add custom blocks, such as ItemsAdder, Oraxen, Nexo, and
 * CraftEngine, so that their blocks can be looked up through eco's own block system.
 *
 * @see ExternalCustomBlocksService
 */
interface CustomBlocksProvider : ServicedProvider<CustomBlocksProvider> {
    /**
     * Register all of this plugin's custom blocks into eco.
     *
     * @see Blocks
     */
    fun registerAllBlocks() {
    }

    /**
     * Register this plugin's [BlockProvider]s into eco.
     */
    fun registerProvider() {
    }

    override val service get() = ExternalCustomBlocksService
}
