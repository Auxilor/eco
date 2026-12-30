package wiki.ecohub.provider.protection

import org.bukkit.entity.Player
import wiki.ecohub.provider.ExternalProviderService

/**
 * Queries [AnticheatProvider]s.
 */
object ExternalAnticheatService : ExternalProviderService<AnticheatProvider>() {
    /**
     * Exempt a player from every anticheat.
     *
     * @param player The player.
     */
    fun exemptPlayer(player: Player) {
        providers.forEachSafely { it.exempt(player) }
    }

    /**
     * Remove a player's exemption from every anticheat.
     *
     * @param player The player.
     */
    fun unexemptPlayer(player: Player) {
        providers.forEachSafely { it.unexempt(player) }
    }
}
