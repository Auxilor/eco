package wiki.ecohub.game.item.lookup

import com.google.common.base.Preconditions
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.CustomItem

/**
 * A group of testable items.
 *
 * @see CustomItem
 *
 * @constructor Create a new group of testable items.
 * @param children The children.
 * @throws IllegalArgumentException If the collection is empty.
 */
open class GroupedTestableItems(
    /**
     * The children.
     */
    private val children: Collection<TestableItem>
) : TestableItem {
    init {
        Preconditions.checkArgument(!children.isEmpty(), "Group must have at least one child!")
    }

    /**
     * If the item matches any children.
     *
     * @param itemStack The item to test.
     * @return If the item matches the test of any children.
     */
    override fun matches(itemStack: ItemStack?): Boolean {
        for (child in children) {
            if (child.matches(itemStack)) {
                return true
            }
        }

        return false
    }

    override fun getItem(): ItemStack = children.first().getItem()

    /**
     * Get matching child for an ItemStack.
     *
     * @param itemStack The ItemStack.
     * @return The matching child, or null if the item matches nothing.
     */
    fun getMatchingChild(itemStack: ItemStack): TestableItem? {
        for (child in children) {
            if (child.matches(itemStack)) {
                return child
            }
        }

        return null
    }

    /**
     * Get the children.
     *
     * @return A copy of the children.
     */
    fun getChildren(): Collection<TestableItem> = ArrayList(children)
}
