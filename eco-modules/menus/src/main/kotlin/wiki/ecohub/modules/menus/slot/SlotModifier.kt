package wiki.ecohub.modules.menus.slot

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.Menu

/**
 * Interface to run on slot modify.
 */
@Deprecated("Use SlotUpdater instead.")
fun interface SlotModifier {
    /**
     * Performs this operation on the given arguments.
     *
     * @param player   The player.
     * @param menu     The menu.
     * @param previous The previous ItemStack.
     */
    fun modify(
        player: Player,
        menu: Menu,
        previous: ItemStack
    )
}
