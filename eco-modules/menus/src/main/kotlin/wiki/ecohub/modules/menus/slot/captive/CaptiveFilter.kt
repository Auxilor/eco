package wiki.ecohub.modules.menus.slot.captive

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.Menu

/**
 * Interface to test if a captive slot is allowed to contain an item given a player and a menu.
 */
fun interface CaptiveFilter {
    /**
     * Get if the item is allowed to be placed in the slot.
     *
     * @param player    The player.
     * @param menu      The menu.
     * @param itemStack The item; null if the item is unknown.
     * @return If the item is allowed.
     */
    fun isAllowed(
        player: Player,
        menu: Menu,
        itemStack: ItemStack?
    ): Boolean
}
