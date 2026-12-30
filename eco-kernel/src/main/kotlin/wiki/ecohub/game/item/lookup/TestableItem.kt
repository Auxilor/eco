package wiki.ecohub.game.item.lookup

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.lookup.Testable

/**
 * An item with a test to see if any item is that item.
 */
interface TestableItem : Testable<ItemStack> {
    /**
     * If an ItemStack matches this item.
     *
     * @param itemStack The item to test.
     * @return If the item matches.
     */
    override fun matches(itemStack: ItemStack?): Boolean

    /**
     * Get an example item.
     *
     * @return The item.
     */
    fun getItem(): ItemStack

    /**
     * If an item matching this test should be marked as a custom item.
     *
     * This is true by default for backwards compatibility reasons.
     *
     * @return If the item should be marked as custom.
     */
    fun shouldMarkAsCustom(): Boolean = true
}
