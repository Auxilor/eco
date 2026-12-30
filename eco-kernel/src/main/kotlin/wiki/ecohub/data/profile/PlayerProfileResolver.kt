package wiki.ecohub.data.profile

import org.bukkit.OfflinePlayer
import java.util.UUID

/**
 * Resolves the UUID that a player's persistent data is stored against.
 *
 * Only [PlayerProfile.load] with an [OfflinePlayer] uses the resolver, so
 * [PlayerProfile.load] with a [UUID] can still be used to reach a player's own data.
 */
fun interface PlayerProfileResolver {
    /**
     * Resolve the UUID for a player.
     *
     * @param player The player.
     * @return The UUID.
     */
    fun resolve(player: OfflinePlayer): UUID
}
