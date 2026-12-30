package wiki.ecohub.game.item.lookup

import org.bukkit.Material
import org.bukkit.inventory.ItemStack

/**
 * Same as material testable items, but doesn't filter out custom items.
 *
 * @constructor Create a new simple recipe part.
 * @param material The material.
 */
open class UnrestrictedMaterialTestableItem(material: Material) : MaterialTestableItem(material) {
    /**
     * If the item matches the material.
     *
     * @param itemStack The item to test.
     * @return If the item is of the specified material.
     */
    override fun matches(itemStack: ItemStack?): Boolean = itemStack != null && itemStack.type == this.material
}
