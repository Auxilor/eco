package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import wiki.ecohub.core.nms.server.OpenInventoryProxy

/**
 * This version's [OpenInventoryProxy], returning the player's NMS container menu.
 */
class OpenInventory : OpenInventoryProxy {
    override fun getOpenInventory(player: Player): Any = (player as CraftPlayer).handle.containerMenu
}
