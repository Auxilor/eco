package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player

private const val PREVIOUS_MENUS_KEY = "previous-menu"

/**
 * The menus [player] came from to reach this one, most recent last. Each player has their own
 * history, stored in this menu's state, so it ends when the menu closes.
 *
 * @param player The player.
 * @return The history, created and stored if there was none.
 */
fun Menu.previousMenus(player: Player): ArrayDeque<Menu> =
    getState(player, PREVIOUS_MENUS_KEY)
        ?: ArrayDeque<Menu>().also { setState(player, PREVIOUS_MENUS_KEY, it) }

/**
 * Record that [player] reached this menu from [from]. Call after opening this menu.
 *
 * @param player The player.
 * @param from The menu they came from.
 */
fun Menu.pushPreviousMenu(player: Player, from: Menu) {
    previousMenus(player).addLast(from)
}

/**
 * Take the menu [player] came from most recently.
 *
 * @param player The player.
 * @return The menu, or null if they came from none.
 */
fun Menu.popPreviousMenu(player: Player): Menu? = previousMenus(player).removeLastOrNull()

/**
 * Forget the menus [player] came from.
 *
 * @param player The player.
 */
fun Menu.clearPreviousMenus(player: Player) {
    previousMenus(player).clear()
}
