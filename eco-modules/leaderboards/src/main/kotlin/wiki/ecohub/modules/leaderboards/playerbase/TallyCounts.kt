package wiki.ecohub.modules.leaderboards.playerbase

import java.util.Collections
import wiki.ecohub.modules.leaderboards.leaderboard.LeaderboardSnapshot

/**
 * An immutable point-in-time set of per-bucket player counts.
 *
 * This is the tally equivalent of [LeaderboardSnapshot]: it is built off the main thread
 * and published by a single volatile reference swap, so it must be genuinely immutable rather
 * than a view over a map that the builder still holds.
 */
class TallyCounts
/**
 * Create new counts.
 *
 * @param buckets The already-copied bucket counts.
 */
private constructor(
    /**
     * The count of players in every bucket, keyed by bucket, unmodifiable.
     */
    val buckets: Map<String, Int>
) {
    /**
     * The sum of every bucket count.
     *
     * This is a total of **memberships, not of distinct players**. A player who is
     * in two buckets is counted in both, and so contributes two to this total, because that is
     * what each of those per-bucket counts means. If your buckets are mutually exclusive then
     * this is also the amount of players; if they are not, it is not, and there is no way to
     * recover the distinct count from per-bucket totals.
     */
    val total: Int = buckets.values.sum()

    /**
     * Get the count of players in a bucket.
     *
     * @param bucket The bucket.
     * @return The count, or zero if the bucket is unknown.
     */
    fun get(bucket: String): Int = this.buckets.getOrDefault(bucket, 0)

    /**
     * Factories and constants for [TallyCounts].
     */
    companion object {
        /**
         * Empty counts, with no buckets.
         *
         * Answers every read without throwing, so it can be used as a placeholder before the first
         * refresh has happened.
         */
        @JvmField
        val EMPTY = TallyCounts(emptyMap())

        /**
         * Create counts from a map of bucket to count.
         *
         * The map is copied, not wrapped, so the caller may retain and mutate the original without
         * affecting the counts. This matters: counts are published to concurrent readers by a
         * volatile swap, and an unmodifiable *view* over a map the builder still mutates would
         * be neither immutable nor safely published.
         *
         * @param buckets The count of players in each bucket, keyed by bucket.
         * @return The counts.
         */
        @JvmStatic
        fun from(buckets: Map<String, Int>): TallyCounts = TallyCounts(Collections.unmodifiableMap(LinkedHashMap(buckets)))
    }
}
