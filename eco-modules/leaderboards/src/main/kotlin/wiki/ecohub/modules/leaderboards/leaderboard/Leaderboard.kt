package wiki.ecohub.modules.leaderboards.leaderboard

import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID
import java.util.concurrent.CompletableFuture

/**
 * A leaderboard, ranking players by a value read from their profile data.
 *
 * Every read on a leaderboard is a plain lookup against the last published
 * [LeaderboardSnapshot]: no I/O, no locking, and no loader. That is the central guarantee
 * of this API, and it is what makes leaderboard reads safe to do from the main thread, from
 * inside a placeholder, and from GUI lore rendering, all of which happen often enough that any
 * per-read work would be felt.
 *
 * The cost is that reads are as fresh as the last refresh, and no fresher.
 */
interface Leaderboard {
    /**
     * Get the ID of the leaderboard.
     *
     * Fully qualified as `plugin:id`, matching the key it is registered and looked up
     * under.
     *
     * @return The ID.
     */
    fun getId(): String

    /**
     * Get the plugin that owns the leaderboard.
     *
     * @return The plugin.
     */
    fun getPlugin(): EcoPlugin

    /**
     * Get the last published snapshot.
     *
     * Returns [LeaderboardSnapshot.EMPTY] until the leaderboard has been refreshed for the
     * first time, so this never returns null and never blocks.
     *
     * @return The snapshot.
     */
    fun getSnapshot(): LeaderboardSnapshot

    /**
     * Get the entry at a position.
     *
     * Positions are one-indexed, so the top entry is at position 1.
     *
     * @param position The position, one-indexed.
     * @return The entry, or null if there is no retained entry at that position.
     */
    fun getTop(position: Int): LeaderboardEntry? = this.getSnapshot().getEntry(position)

    /**
     * Get the raw position of a player.
     *
     * Uncapped, so a player outside the retained entries still has a position.
     *
     * @param uuid The UUID of the player.
     * @return The position, one-indexed, or null if the player is unranked.
     */
    fun getPosition(uuid: UUID): Int? = this.getSnapshot().getRank(uuid)

    /**
     * Get the standing of a player, as an exact position, a percentile band, or unranked.
     *
     * @param uuid The UUID of the player.
     * @return The rank.
     */
    fun getRank(uuid: UUID): LeaderboardRank

    /**
     * Refresh the leaderboard now, rather than waiting for the next scheduled refresh.
     *
     * The rebuild happens off the main thread. The new snapshot is published when the returned
     * future completes; until then, reads keep answering from the previous snapshot.
     *
     * If leaderboards are disabled in the config, or the refresh executor is shutting down, no
     * refresh happens at all and an already-completed future is returned. A completed future is
     * therefore not a promise that a new snapshot was published.
     *
     * @return A future completed once the refresh has finished, whether or not it published a
     *         new snapshot.
     */
    fun refresh(): CompletableFuture<Unit>
}
