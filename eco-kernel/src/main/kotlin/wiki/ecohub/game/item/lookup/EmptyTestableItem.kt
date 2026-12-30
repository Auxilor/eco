package wiki.ecohub.game.item.lookup

import org.bukkit.Material
import org.bukkit.inventory.ItemStack

/**
 * Air or null items.
 *
 * @constructor Create a new empty recipe part.
 */
open class EmptyTestableItem : TestableItem {
    /**
     * If the item is empty.
     *
     * @param itemStack The item to test.
     * @return If the item is empty.
     */
    override fun matches(itemStack: ItemStack?): Boolean = itemStack == null || itemStack.type.isAir

    override fun getItem(): ItemStack = ItemStack(Material.AIR)
}
