package wiki.ecohub.modules.leaderboards.leaderboard

import java.util.Collections
import java.util.UUID

/**
 * An immutable point-in-time view of a leaderboard.
 *
 * The retained entries may be capped (by a max-entries setting) while the rank lookup is
 * uncapped, so a player can always find their own rank even when they fall outside the retained
 * top-N. In other words, [getRank] can return a rank for which
 * [getEntry] has no entry.
 *
 * Both collections are copied, so the caller may retain and mutate the originals without
 * affecting the snapshot.
 *
 * @param entries        The retained entries, in leaderboard order. May be capped.
 * @param ranks          The rank of every tracked player, one-indexed. Never capped.
 * @property trackedPlayers The amount of players that were ranked.
 * @property builtAt        The time at which the snapshot was built, in milliseconds.
 */
class LeaderboardSnapshot(
    entries: List<LeaderboardEntry>,
    ranks: Map<UUID, Int>,
    /**
     * The amount of players that were ranked.
     *
     * This is not capped by the amount of retained entries.
     */
    val trackedPlayers: Int,
    /**
     * The time at which the snapshot was built, in milliseconds.
     */
    val builtAt: Long
) {
    /**
     * The retained entries, in leaderboard order, unmodifiable.
     */
    val entries: List<LeaderboardEntry> = Collections.unmodifiableList(ArrayList(entries))

    // One-indexed.
    private val ranks: Map<UUID, Int> = Collections.unmodifiableMap(LinkedHashMap(ranks))

    /**
     * Get the entry at a position.
     *
     * Positions are one-indexed, so the top entry is at position 1. Anything outside the retained
     * entries, including zero and negative positions, returns null.
     *
     * @param position The position, one-indexed.
     * @return The entry, or null if there is no retained entry at that position.
     */
    fun getEntry(position: Int): LeaderboardEntry? {
        if (position < 1 || position > this.entries.size) {
            return null
        }

        return this.entries[position - 1]
    }

    /**
     * Get the rank of a player.
     *
     * Ranks are one-indexed and uncapped, so a player outside the retained entries still has a
     * rank. With `leaderboards.shared-tie-ranks` on, tied players share a rank and the
     * next one skips past them (1, 2, 2, 4).
     *
     * @param uuid The UUID of the player.
     * @return The rank, or null if the player was not ranked.
     */
    fun getRank(uuid: UUID): Int? = this.ranks[uuid]

    /**
     * Get if the snapshot tracks no players.
     *
     * @return If the snapshot is empty.
     */
    fun isEmpty(): Boolean = this.trackedPlayers == 0

    /**
     * Constants for [LeaderboardSnapshot].
     */
    companion object {
        /**
         * An empty snapshot, tracking no players.
         *
         * Answers every read without throwing, so it can be used as a placeholder before the first
         * leaderboard has been built.
         */
        @JvmField
        val EMPTY = LeaderboardSnapshot(emptyList(), emptyMap(), 0, 0L)
    }
}
