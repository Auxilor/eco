package wiki.ecohub.modules.leaderboards.leaderboard

import wiki.ecohub.modules.leaderboards.leaderboard.LeaderboardRank.Companion.percent
import kotlin.math.pow

/**
 * A player's standing on a leaderboard: either an exact position, a percentile band, or
 * unranked.
 *
 * Percentile bands exist because an exact position stops being meaningful on a large
 * playerbase: a player is better told they are in the top 5% than that they are #4,182. An
 * exact cutoff of zero means positions are always reported exactly, however large they get.
 */
class LeaderboardRank
/**
 * Create a new leaderboard rank.
 *
 * @param rank    The exact rank, or null.
 * @param percent The percentile, or null.
 */
private constructor(
    /**
     * The exact rank, one-indexed, or null if this is not an exact rank.
     */
    val rank: Int?,
    /**
     * The percentile, or null if this is not a percentile.
     */
    val percent: Double?
) {
    /**
     * If this is an exact rank.
     */
    val isExact: Boolean
        get() = this.rank != null

    /**
     * If this is a percentile.
     */
    val isPercent: Boolean
        get() = this.percent != null

    /**
     * If the player is unranked.
     */
    val isUnranked: Boolean
        get() = this.rank == null && this.percent == null

    /**
     * Factories for [LeaderboardRank].
     */
    companion object {
        /**
         * The shared unranked instance.
         */
        private val UNRANKED = LeaderboardRank(null, null)

        /**
         * Create an exact rank.
         *
         * @param rank The rank, one-indexed.
         * @return The leaderboard rank.
         */
        @JvmStatic
        fun exact(rank: Int): LeaderboardRank = LeaderboardRank(rank, null)

        /**
         * Create a percentile rank.
         *
         * @param percent The percentile, where a lower value is a better standing.
         * @return The leaderboard rank.
         */
        @JvmStatic
        fun percent(percent: Double): LeaderboardRank = LeaderboardRank(null, percent)

        /**
         * Get the unranked standing, for players with no leaderboard position.
         *
         * @return The leaderboard rank.
         */
        @JvmStatic
        fun unranked(): LeaderboardRank = UNRANKED

        /**
         * Create a standing from a raw rank.
         *
         * Ranks at or inside the exact cutoff are reported exactly; ranks beyond it are converted to
         * a percentile, because a large playerbase is better told "top 5%" than "#4,182". An exact
         * cutoff of zero means the rank is always reported exactly.
         *
         * @param rank           The rank, one-indexed, or null if the player is unranked.
         * @param trackedPlayers The amount of players that were ranked.
         * @param exactCutoff    The highest rank to report exactly, or zero to always report exactly.
         * @param decimalPlaces  The amount of decimal places to round the percentile to.
         * @return The leaderboard rank.
         */
        @JvmStatic
        fun from(
            rank: Int?,
            trackedPlayers: Int,
            exactCutoff: Int,
            decimalPlaces: Int
        ): LeaderboardRank {
            if (rank == null) {
                return unranked()
            }

            if (exactCutoff == 0 || rank <= exactCutoff) {
                return exact(rank)
            }

            if (trackedPlayers <= 0) {
                return unranked()
            }

            val factor = 10.0.pow(decimalPlaces)
            val raw = rank.toDouble() / trackedPlayers.toDouble() * 100.0

            return percent(Math.round(raw * factor) / factor)
        }
    }
}
