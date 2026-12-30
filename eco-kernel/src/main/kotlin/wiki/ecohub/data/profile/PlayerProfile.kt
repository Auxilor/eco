package wiki.ecohub.data.profile

import org.bukkit.OfflinePlayer
import wiki.ecohub.core.Eco
import java.util.UUID

/**
 * Persistent data storage interface for players.
 *
 * Profiles save automatically, so there is no need to save after changes.
 */
interface PlayerProfile : Profile {
    /**
     * Factory functions for loading player profiles.
     */
    companion object {
        /**
         * Load a player profile.
         *
         * Only the player's UUID is used, so this works for offline players.
         *
         * @param player The player.
         * @return The profile.
         */
        @JvmStatic
        fun load(player: OfflinePlayer): PlayerProfile = load(Eco.get().getPlayerProfileResolver().resolve(player))

        /**
         * Load a player profile.
         *
         * Loading a profile does not itself read any persistent data; values are only
         * fetched when [Profile.read]
         * is called.
         *
         * @param uuid The player's UUID.
         * @return The profile.
         */
        @JvmStatic
        fun load(uuid: UUID): PlayerProfile = Eco.get().loadPlayerProfile(uuid)
    }
}
