package wiki.ecohub.modules.leaderboards.value

import wiki.ecohub.core.Eco
import wiki.ecohub.data.profile.Profile
import java.util.UUID

/**
 * Reads the values that a leaderboard ranks players by.
 *
 * Called off the main thread on the refresh schedule, with every uuid that has saved profile
 * data. Implementations must be thread-safe and must not call the Bukkit API.
 *
 * **Do not read through [Profile].**
 * `PlayerProfile.load(uuid)` inserts into the profile handler's loaded-profile map, which
 * is only cleared when a player quits, so a playerbase-wide scan through `profile` retains
 * one profile object per uuid for the lifetime of the server. Use
 * [Eco.readAllProfileValues]
 * instead, which reads in bulk without loading or retaining anything.
 */
fun interface LeaderboardValueProvider {
    /**
     * Read the values to rank by.
     *
     * Returning fewer uuids than were given is expected and supported: the uuids that are left
     * out are simply unranked.
     *
     * @param uuids Every uuid with saved profile data.
     * @return The values, keyed by uuid.
     */
    fun readValues(uuids: Set<UUID>): Map<UUID, Double>
}
