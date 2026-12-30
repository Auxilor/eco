package wiki.ecohub.provider.ui

import org.bukkit.entity.Player
import wiki.ecohub.provider.ServicedProvider

/**
 * Wrapper interface for menu providers.
 *
 * Implemented by the menus module, so that eco can ask whether a player has a menu open
 * without depending on the menu API directly.
 *
 * @see ExternalMenuService
 */
interface MenuProvider : ServicedProvider<MenuProvider> {
    /**
     * Get if a player has a menu open.
     *
     * @param player The player.
     * @return If the player has a menu open.
     */
    fun hasOpenMenu(player: Player): Boolean

    override val service get() = ExternalMenuService
}
