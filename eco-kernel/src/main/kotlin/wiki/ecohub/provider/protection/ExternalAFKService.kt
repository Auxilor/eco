package wiki.ecohub.provider.protection

import org.bukkit.entity.Player
import wiki.ecohub.provider.ExternalProviderService

/**
 * Queries [AFKProvider]s.
 */
object ExternalAFKService : ExternalProviderService<AFKProvider>() {
    /**
     * Get if a player is AFK.
     *
     * @param player The player.
     * @return If any provider reports the player as AFK.
     */
    fun isAfk(player: Player): Boolean = providers.anySafely { it.isAfk(player) }
}
