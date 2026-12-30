package wiki.ecohub.provider.content

import wiki.ecohub.provider.ServicedProvider

/**
 * Wrapper interface for custom item providers.
 *
 * Implemented for plugins that add custom items, such as ItemsAdder, Oraxen, Nexo,
 * CraftEngine, MythicMobs, ExecutableItems, HeadDatabase, and ItemBridge, so that their
 * items can be looked up through eco's own item system.
 *
 * @see ExternalCustomItemsService
 */
interface CustomItemsProvider : ServicedProvider<CustomItemsProvider> {
    /**
     * Register all of this plugin's custom items into eco.
     *
     * @see Items
     */
    fun registerAllItems() {
    }

    /**
     * Register this plugin's [ItemProvider]s into eco.
     */
    fun registerProvider() {
    }

    override val service get() = ExternalCustomItemsService
}
