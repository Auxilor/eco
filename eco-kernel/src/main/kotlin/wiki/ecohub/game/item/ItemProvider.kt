package wiki.ecohub.game.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupProvider

/**
 * A provider of items for one namespace, registered with [Items.registerProvider].
 *
 * @see LookupProvider
 */
abstract class ItemProvider(namespace: String) : LookupProvider<TestableItem>(namespace) {
    /**
     * Get the item ID of an ItemStack, the reverse of [provideForKey].
     *
     * Providers only register their items when a request is made, so this is what lets
     * an item be recognised before anything has looked it up.
     *
     * @param itemStack The ItemStack.
     * @return The item ID, or null if the ItemStack isn't from this provider.
     */
    open fun getKey(itemStack: ItemStack): String? = null
}
