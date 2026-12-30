package wiki.ecohub.provider.ui

import org.bukkit.entity.Player
import wiki.ecohub.provider.ExternalProviderService

/**
 * Queries [MenuProvider]s.
 */
object ExternalMenuService : ExternalProviderService<MenuProvider>() {
    /**
     * Get if a player has a menu open.
     *
     * @param player The player.
     * @return If any provider reports the player as having a menu open.
     */
    fun hasOpenMenu(player: Player): Boolean = providers.anySafely { it.hasOpenMenu(player) }
}
