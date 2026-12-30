package wiki.ecohub.core.nms.server

import org.bukkit.entity.Player

/**
 * Proxy for reading a player's open container.
 */
interface OpenInventoryProxy {
    /** Returns the NMS container menu the player currently has open. */
    fun getOpenInventory(player: Player): Any
}
