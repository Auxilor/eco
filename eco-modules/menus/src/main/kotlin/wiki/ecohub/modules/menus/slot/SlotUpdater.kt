package wiki.ecohub.modules.menus.slot

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.Menu

/**
 * Interface to run on slot update.
 */
fun interface SlotUpdater {
    /**
     * Performs this operation on the given arguments.
     *
     * @param player   The player.
     * @param menu     The menu.
     * @param previous The previous ItemStack.
     * @return The new ItemStack, or null to show an empty slot.
     */
    fun update(
        player: Player,
        menu: Menu,
        previous: ItemStack
    ): ItemStack?
}
