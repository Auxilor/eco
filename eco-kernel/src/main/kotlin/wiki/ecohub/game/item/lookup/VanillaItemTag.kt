package wiki.ecohub.game.item.lookup

import org.bukkit.Material
import org.bukkit.Tag
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.materialOf

/**
 * A vanilla item tag.
 *
 * @constructor Create a new vanilla item tag.
 * @param identifier The identifier.
 * @property tag        The tag.
 */
class VanillaItemTag(
    /**
     * The identifier.
     */
    private val identifier: String,

    /**
     * The tag.
     */
    val tag: Tag<Material>
) : ItemTag {
    override fun getIdentifier(): String = identifier

    override fun matches(itemStack: ItemStack): Boolean = tag.isTagged(itemStack.type)

    override fun getExampleItem(): ItemStack = ItemStack(tag.values.firstOrNull() ?: materialOf("minecraft:stone"))
}
