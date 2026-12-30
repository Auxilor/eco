package wiki.ecohub.modules.menus.slot

import org.bukkit.event.inventory.InventoryClickEvent
import wiki.ecohub.modules.menus.menu.Menu

/**
 * Interface to run on slot click.
 */
fun interface SlotHandler {
    /**
     * Performs this operation on the given arguments.
     *
     * @param event The click event.
     * @param slot  The slot that was clicked.
     * @param menu  The menu.
     */
    fun handle(
        event: InventoryClickEvent,
        slot: Slot,
        menu: Menu
    )
}
