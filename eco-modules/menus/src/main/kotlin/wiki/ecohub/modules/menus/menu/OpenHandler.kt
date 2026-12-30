package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player

/**
 * Interface to run on menu open.
 */
fun interface OpenHandler {
    /**
     * Performs this operation on the given arguments.
     *
     * @param player The player.
     * @param menu   The menu.
     */
    fun handle(
        player: Player,
        menu: Menu
    )
}
