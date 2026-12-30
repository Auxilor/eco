package wiki.ecohub.modules.leaderboards.playerbase

import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.CompletableFuture
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard

/**
 * A count of how many players fall into each of a set of buckets, refreshed on the leaderboard
 * schedule.
 *
 * Use this for "how many players are X" questions that have no ordering: how many players have a
 * job active, how many are in each rank, how many have completed a quest. A [Leaderboard]
 * answers a different question -- who is top, and where does this player stand -- and modelling a
 * plain count as a leaderboard would invent an ordering that the underlying data does not have.
 *
 * Like a leaderboard, every read here is a plain lookup against the last published
 * [TallyCounts]: reads never block, never compute, and never do I/O, so they are safe from
 * the main thread, from a placeholder, and from GUI lore. The cost is the same too -- reads are
 * as fresh as the last refresh, and no fresher.
 */
interface PlayerbaseTally {
    /**
     * Get the ID of the tally.
     *
     * Fully qualified as `plugin:id`, matching the key it is registered and looked up
     * under.
     *
     * @return The ID.
     */
    fun getId(): String

    /**
     * Get the plugin that owns the tally.
     *
     * @return The plugin.
     */
    fun getPlugin(): EcoPlugin

    /**
     * Get the last published counts.
     *
     * Returns [TallyCounts.EMPTY] until the tally has been refreshed for the first time, so
     * this never returns null and never blocks.
     *
     * @return The counts.
     */
    fun getCounts(): TallyCounts

    /**
     * Get the count of players in a bucket.
     *
     * @param bucket The bucket.
     * @return The count, or zero if the bucket is unknown.
     */
    fun getCount(bucket: String): Int = this.getCounts().get(bucket)

    /**
     * Refresh the tally now, rather than waiting for the next scheduled refresh.
     *
     * The recount happens off the main thread. The new counts are published when the returned
     * future completes; until then, reads keep answering from the previous counts.
     *
     * @return A future completed once the new counts have been published.
     */
    fun refresh(): CompletableFuture<Unit>
}
