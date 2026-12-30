package wiki.ecohub.modules.menus.slot

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.Menu

/**
 * Interface to run on slot display.
 */
fun interface SlotProvider {
    /**
     * Performs this operation on the given arguments.
     *
     * @param player The player.
     * @param menu   The menu.
     * @return The ItemStack, or null to show an empty slot.
     */
    fun provide(
        player: Player,
        menu: Menu
    ): ItemStack?
}
