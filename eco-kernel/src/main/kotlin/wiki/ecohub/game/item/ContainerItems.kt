package wiki.ecohub.game.item

import org.bukkit.Location
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.lookup.TestableStack

/**
 * The item a lookup tests for, without its amount.
 */
val TestableItem.withoutAmount: TestableItem
    get() = (this as? TestableStack)?.handle ?: this

/**
 * The amount a lookup asks for, or 1 if it has none.
 */
val TestableItem.lookupAmount: Int
    get() = (this as? TestableStack)?.amount ?: 1

/**
 * Where the block or entity of this inventory is, or null if it has none.
 *
 * Spigot throws instead of returning null for a workstation that a command opened.
 */
val Inventory.locationOrNull: Location?
    get() = runCatching { location }.getOrNull()

/**
 * Count the items in this inventory that match an item.
 *
 * @param item The item to match.
 * @return The total amount of matching items.
 */
fun Inventory.countMatching(item: TestableItem): Int =
    this.contents.filterNotNull().filter { item.matches(it) }.sumOf { it.amount }

/**
 * Remove up to an amount of items matching an item.
 *
 * @param item The item to match.
 * @param amount The most to remove.
 * @return The items removed.
 */
fun Inventory.removeMatching(item: TestableItem, amount: Int): List<ItemStack> {
    val removed = mutableListOf<ItemStack>()
    var remaining = amount

    for (slot in 0 until this.size) {
        val stack = this.getItem(slot)

        if (remaining <= 0 || stack == null || !item.matches(stack)) {
            continue
        }

        val taken = stack.amount.coerceAtMost(remaining)
        removed += stack.clone().apply { this.amount = taken }
        remaining -= taken

        this.setItem(slot, if (taken == stack.amount) null else stack.apply { this.amount -= taken })
    }

    return removed
}
