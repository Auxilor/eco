package wiki.ecohub.modules.leaderboards.leaderboard

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import java.util.UUID

/**
 * A single position on a leaderboard.
 *
 * Entries hold no Bukkit state beyond a UUID, so they can be built and inspected off the main
 * thread and without a running server.
 *
 * @property position The position, one-indexed.
 * @property uuid     The UUID of the player.
 * @property value    The value that the player was ranked by.
 */
class LeaderboardEntry(
    /**
     * The position on the leaderboard.
     *
     * Positions are one-indexed, so the top entry is at position 1. With
     * `leaderboards.shared-tie-ranks` on, tied players share a position and the next one
     * skips past them (1, 2, 2, 4), so this can be lower than the index the entry was read from
     * with [Leaderboard.getTop].
     */
    val position: Int,
    /**
     * The UUID of the player.
     */
    val uuid: UUID,
    /**
     * The value that the player was ranked by.
     *
     * Stored as a double for uniformity across plugins: a currency balance, a skill level and a
     * collection count are all ranked the same way. Format it for display with the plugin's own
     * formatter.
     */
    val value: Double
) {
    /**
     * The player.
     *
     * Resolved on call rather than stored, so building a snapshot never touches the
     * OfflinePlayer cache.
     */
    val player: OfflinePlayer
        get() = Bukkit.getServer().getOfflinePlayer(this.uuid)
}
