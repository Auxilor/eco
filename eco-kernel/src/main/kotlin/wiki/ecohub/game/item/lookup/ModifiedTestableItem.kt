package wiki.ecohub.game.item.lookup

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.CustomItem
import java.util.function.Predicate

/**
 * Existing testable items with an extra filter.
 *
 * @see CustomItem
 *
 * @constructor Create a new modified testable item.
 * @property handle  The underlying item that must also match.
 * @property test    The extra filter applied on top of the underlying item.
 * @param example The example item returned by [getItem].
 */
open class ModifiedTestableItem(
    /**
     * The underlying item that must also match.
     */
    val handle: TestableItem,

    /**
     * The extra filter applied on top of the handle.
     */
    val test: Predicate<ItemStack>,

    /**
     * The item for the modified test.
     */
    private val example: ItemStack
) : TestableItem {
    /**
     * If the item matches both the underlying item and the extra filter.
     *
     * @param itemStack The item to test.
     * @return If the item is non-null, matches the handle, and passes the extra filter.
     */
    override fun matches(itemStack: ItemStack?): Boolean = itemStack != null && handle.matches(itemStack) && test.test(itemStack)

    override fun getItem(): ItemStack = example
}
