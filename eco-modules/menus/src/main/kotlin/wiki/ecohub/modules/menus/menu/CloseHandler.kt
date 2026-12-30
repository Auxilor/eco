package wiki.ecohub.modules.menus.menu

import org.bukkit.event.inventory.InventoryCloseEvent

/**
 * Interface to run on menu close.
 */
fun interface CloseHandler {
    /**
     * Performs this operation on the given arguments.
     *
     * @param event The close event.
     * @param menu  The menu.
     */
    fun handle(
        event: InventoryCloseEvent,
        menu: Menu
    )
}
