package wiki.ecohub.modules.menus.drag

import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.ItemStack

/**
 * Applies registered drag-and-drop handlers when a player clicks one item onto another in their inventory.
 *
 * Creative mode clicks and result slots are ignored. A successful apply uses up one item from the cursor.
 */
class DragAndDropShellListener : Listener {
    /**
     * Find the first drag-and-drop handler that matches the cursor and clicked items, apply it and cancel the click.
     *
     * @param event The click event.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onClick(event: InventoryClickEvent) {
        if (event.whoClicked.gameMode == GameMode.CREATIVE || event.slotType == InventoryType.SlotType.RESULT) return

        val current = event.currentItem ?: return
        val cursor = event.cursor
        if (current.type.isAir || cursor.type.isAir) return

        val clickedInventory = event.clickedInventory ?: return
        val player = event.whoClicked as? Player ?: return

        val isOwnInventory = clickedInventory == event.whoClicked.inventory
        val isCraftingGrid = event.view.topInventory.type == InventoryType.CRAFTING

        val (handler) = DragAndDropHandlers.all()
            .filter { (_, settings) -> isOwnInventory || settings.allowCraftingTableNonResultSlot && isCraftingGrid }
            .firstOrNull { (handler) -> handler.matches(cursor, current) }
            ?: return

        if (handler.apply(player, cursor, current) == DragAndDropResult.APPLIED) {
            consumeCursor(player, cursor)
        }

        event.isCancelled = true
    }

    private fun consumeCursor(player: Player, cursor: ItemStack) {
        if (cursor.amount > 1) {
            cursor.amount -= 1
            player.setItemOnCursor(cursor)
        } else {
            player.setItemOnCursor(ItemStack(Material.AIR))
        }
    }
}
