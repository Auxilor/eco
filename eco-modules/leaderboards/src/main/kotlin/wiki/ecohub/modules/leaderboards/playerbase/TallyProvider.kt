package wiki.ecohub.modules.leaderboards.playerbase

import wiki.ecohub.core.Eco
import wiki.ecohub.data.profile.Profile
import java.util.UUID

/**
 * Counts the players in each bucket of a [PlayerbaseTally].
 *
 * Called off the main thread on the leaderboard refresh schedule, with every uuid that has saved
 * profile data. Implementations must be thread-safe and must not call the Bukkit API.
 *
 * **Do not read through [Profile].**
 * `PlayerProfile.load(uuid)` inserts into the profile handler's loaded-profile map, which
 * is only cleared when a player quits, so a playerbase-wide scan through `profile` retains
 * one profile object per uuid for the lifetime of the server. Use
 * [Eco.readAllProfileValues]
 * instead, which reads in bulk without loading or retaining anything.
 *
 * **Make sure the read you use has no side effects.** A convenience getter that
 * migrates legacy data inline, or writes back a normalised value, is harmless when a player calls
 * it once on join and catastrophic here: this runs across the entire playerbase, on a schedule,
 * so one hidden write per player becomes a full-playerbase write every refresh interval. Read the
 * stored value directly rather than going through such a getter.
 */
fun interface TallyProvider {
    /**
     * Count the players in each bucket.
     *
     * Buckets with no players may be omitted or reported as zero; both read back as zero.
     *
     * @param uuids Every uuid with saved profile data.
     * @return The count of players in each bucket, keyed by bucket.
     */
    fun countBuckets(uuids: Set<UUID>): Map<String, Int>
}
