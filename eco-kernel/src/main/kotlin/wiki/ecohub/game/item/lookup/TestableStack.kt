package wiki.ecohub.game.item.lookup

import com.google.common.base.Preconditions
import org.bukkit.inventory.ItemStack

/**
 * Stacks of items.
 *
 * Wraps another [TestableItem] and additionally requires the tested stack to have
 * at least a given amount.
 *
 * @constructor Create a new testable stack.
 * @property handle The underlying item. Cannot itself be a [TestableStack] or an
 *               [EmptyTestableItem].
 * @property amount The minimum amount.
 * @throws IllegalArgumentException If the item is a [TestableStack] or an
 *                                  [EmptyTestableItem].
 */
open class TestableStack(
    /**
     * The underlying item that must also match.
     */
    val handle: TestableItem,

    /**
     * The minimum amount required.
     */
    val amount: Int
) : TestableItem {
    init {
        Preconditions.checkArgument(handle !is TestableStack, "You can't stack a stack!")
        Preconditions.checkArgument(handle !is EmptyTestableItem, "You can't stack air!")
    }

    /**
     * If the item matches the underlying item and has at least the required amount.
     *
     * @param itemStack The item to test.
     * @return If the item is non-null, matches the handle, and has an amount of at least
     *         [amount].
     */
    override fun matches(itemStack: ItemStack?): Boolean = itemStack != null && handle.matches(itemStack) && itemStack.amount >= amount

    override fun getItem(): ItemStack {
        val temp = handle.getItem().clone()
        temp.amount = amount
        return temp
    }
}
