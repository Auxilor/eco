package wiki.ecohub.modules.menus.listener

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.modules.menus.helper.removeForcedRenderedInventory

/**
 * Stops forcing a rendered menu on players who leave the server.
 */
object GUIQuitListener : Listener {
    /**
     * Remove any forced rendered inventory for the quitting player.
     *
     * @param event The quit event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun handleQuit(event: PlayerQuitEvent) {
        event.player.removeForcedRenderedInventory()
    }
}
