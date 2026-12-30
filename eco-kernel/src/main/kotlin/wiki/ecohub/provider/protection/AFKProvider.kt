package wiki.ecohub.provider.protection

import org.bukkit.entity.Player
import wiki.ecohub.provider.ServicedProvider

/**
 * Wrapper interface for AFK providers.
 *
 * Implemented for plugins that track player AFK state, such as Essentials and CMI,
 * so that eco can ask whether a player is currently AFK without depending on them directly.
 *
 * @see ExternalAFKService
 */
interface AFKProvider : ServicedProvider<AFKProvider> {
    /**
     * Get if a player is afk.
     *
     * @param player The player.
     * @return If afk.
     */
    fun isAfk(player: Player): Boolean

    override val service get() = ExternalAFKService
}
