package wiki.ecohub.core.event.patch

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.PrepareGrindstoneEvent
import org.bukkit.inventory.GrindstoneInventory
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.ItemArgParsers

/**
 * Stops items marked as ungrindable from being used in a grindstone.
 */
object UngrindablePatch : Listener {
    /**
     * Clear the grindstone result if an input is ungrindable.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onPrepareGrindstone(event: PrepareGrindstoneEvent) {
        if (hasUngrindableInput(event.inventory)) {
            event.result = null
        }
    }

    /**
     * Cancel taking a grindstone result if an input is ungrindable.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onGrindstoneClick(event: InventoryClickEvent) {
        if (event.rawSlot != 2) return
        val inventory = event.view.topInventory as? GrindstoneInventory ?: return

        if (hasUngrindableInput(inventory)) {
            event.isCancelled = true
            inventory.setItem(2, null)
        }
    }

    private fun hasUngrindableInput(inventory: GrindstoneInventory): Boolean =
        isUngrindable(inventory.getItem(0)) || isUngrindable(inventory.getItem(1))

    private fun isUngrindable(item: ItemStack?): Boolean =
        item != null && ItemArgParsers.ungrindable.test(item)
}
