package wiki.ecohub.game.item.lookup

import com.google.common.base.Preconditions
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.Items

/**
 * Default vanilla items.
 *
 * Matches items of a given [Material] that are not custom items, so a custom item
 * built on top of the same material will not satisfy this part. Use
 * [UnrestrictedMaterialTestableItem] to match on material alone.
 *
 * @constructor Create a new simple recipe part.
 * @property material The material.
 * @throws IllegalArgumentException If the material is [Material.AIR].
 */
open class MaterialTestableItem(
    /**
     * The material.
     */
    val material: Material
) : TestableItem {
    init {
        Preconditions.checkArgument(!material.isAir, "You can't have air as the type!")
    }

    /**
     * If the item matches the material and is not a custom item.
     *
     * @param itemStack The item to test.
     * @return If the item is of the specified material and is not a custom item.
     */
    override fun matches(itemStack: ItemStack?): Boolean {
        val simpleMatches = itemStack != null && itemStack.type == material

        if (!simpleMatches) {
            return false
        }

        return !Items.isCustomItem(itemStack)
    }

    override fun getItem(): ItemStack = ItemStack(material)
}
