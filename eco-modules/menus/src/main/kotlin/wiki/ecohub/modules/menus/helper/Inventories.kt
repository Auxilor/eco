package wiki.ecohub.modules.menus.helper

import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.RenderedInventory
import wiki.ecohub.modules.menus.menu.inventories

/**
 * The slots of this inventory that a shift-click would move [item] into, in the order vanilla
 * fills them: partial stacks of the same item first, then as many empty slots as it needs.
 */
internal fun Inventory.shiftClickDestinations(item: ItemStack): List<Int> {
    var remaining = item.amount
    val destinations = mutableListOf<Int>()

    for ((index, stack) in contents.withIndex()) {
        if (remaining <= 0) {
            break
        }

        if (stack != null && stack.isSimilar(item)) {
            val stackLimit = stack.maxStackSize.coerceAtMost(maxStackSize)

            if (stack.amount < stackLimit) {
                destinations += index
                remaining -= stackLimit - stack.amount
            }
        }
    }

    val emptyLimit = item.maxStackSize.coerceAtMost(maxStackSize)

    for ((index, stack) in contents.withIndex()) {
        if (remaining <= 0) {
            break
        }

        if (stack == null || stack.type.isAir) {
            destinations += index
            remaining -= emptyLimit
        }
    }

    return destinations
}

/**
 * Get the rendered menu this inventory belongs to.
 *
 * @return The rendered menu, or null if the inventory is not an eco menu.
 */
fun Inventory.asRenderedInventory(): RenderedInventory? =
    inventories[this]

/**
 * Get the menu this inventory belongs to.
 *
 * @return The menu, or null if the inventory is not an eco menu.
 */
fun Inventory.getMenu(): Menu? =
    this.asRenderedInventory()?.menu
