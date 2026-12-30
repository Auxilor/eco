package wiki.ecohub.game.item.lookup

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.materialOf

/**
 * A testable item that matches every item in an [ItemTag].
 *
 * @constructor Create a new testable item for a tag.
 * @property tag The tag.
 */
class ItemTagTestableItem(
    /**
     * The tag.
     */
    val tag: ItemTag
) : TestableItem {
    /**
     * Get one item for every material in the tag, for display.
     *
     * Tags that are not backed by a vanilla tag return only the example item.
     *
     * @return The items.
     */
    fun getDisplayItems(): List<ItemStack> {
        if (tag is VanillaItemTag) {
            val items = tag.tag.values.filter { it.isItem }.map { ItemStack(it) }

            if (items.isNotEmpty()) {
                return items
            }
        }

        return listOf(getItem())
    }

    override fun matches(itemStack: ItemStack?): Boolean = itemStack != null && tag.matches(itemStack)

    override fun getItem(): ItemStack = tag.getExampleItem() ?: ItemStack(materialOf("minecraft:stone"))

    override fun toString(): String = "ItemTagTestableItem{tag=${tag.getIdentifier()}}"
}
