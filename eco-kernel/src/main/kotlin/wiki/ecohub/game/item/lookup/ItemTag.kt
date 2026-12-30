package wiki.ecohub.game.item.lookup

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.lookup.LookupTag

/**
 * A group of items that share a common trait.
 */
interface ItemTag : LookupTag<TestableItem> {
    /**
     * Check if an item matches the tag.
     *
     * @param itemStack The item to check.
     * @return If the item matches the tag.
     */
    fun matches(itemStack: ItemStack): Boolean

    /**
     * Get an example item.
     *
     * @return The example item, or null if the tag does not provide one.
     */
    fun getExampleItem(): ItemStack? = null

    /**
     * Convert this tag to a testable item.
     *
     * @return The testable item.
     */
    override fun toTestable(): TestableItem = ItemTagTestableItem(this)
}
