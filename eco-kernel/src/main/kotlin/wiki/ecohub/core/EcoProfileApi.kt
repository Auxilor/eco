package wiki.ecohub.core

import wiki.ecohub.data.Bookkeeping
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.PlayerProfile
import wiki.ecohub.data.profile.PlayerProfileResolver
import wiki.ecohub.data.profile.ServerProfile
import java.util.UUID

/**
 * Loads player and server profiles.
 */
interface EcoProfileApi {
    /**
     * Register a persistent data key to be stored.
     *
     * @param key The key.
     */
    fun registerPersistentKey(key: PersistentDataKey<*>)

    /**
     * Get all registered keys.
     *
     * @return The keys.
     */
    fun getPersistentDataKeys(): Set<PersistentDataKey<*>>

    /**
     * Load a player profile.
     *
     * @param uuid The UUID.
     * @return The profile.
     */
    fun loadPlayerProfile(uuid: UUID): PlayerProfile

    /**
     * Load the server profile.
     *
     * @return The profile.
     */
    fun getServerProfile(): ServerProfile

    /**
     * Get eco's own bookkeeping store, kept in the local database.
     *
     * @return The bookkeeping.
     */
    fun getBookkeeping(): Bookkeeping

    /**
     * Set the resolver used to decide which UUID a player's data is stored against.
     *
     * @param resolver The resolver, or null to store data against the player's own UUID.
     */
    fun setPlayerProfileResolver(resolver: PlayerProfileResolver?)

    /**
     * Get the resolver used to decide which UUID a player's data is stored against.
     *
     * @return The resolver, resolving to the player's own UUID if none has been set.
     */
    fun getPlayerProfileResolver(): PlayerProfileResolver
}
