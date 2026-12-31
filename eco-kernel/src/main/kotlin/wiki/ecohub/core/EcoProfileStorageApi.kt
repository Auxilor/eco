package wiki.ecohub.core

import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.Profile
import java.util.UUID

/**
 * Reads saved profile data in bulk, and follows changes to it.
 */
interface EcoProfileStorageApi {
    /**
     * Get every UUID with saved profile data in the server's configured data handler.
     *
     * This is a blocking operation and must not be called on the main thread.
     *
     * The uuids come from the **default** handler only, never from the local one. A key
     * declared as saved locally is read from local storage, so a leaderboard over such a key on
     * a server with a remote default handler sees an incomplete playerbase: players who exist
     * only in local storage are never enumerated, and so are never ranked. Unioning both
     * handlers is deliberately not done, because it would make every refresh pay for two full
     * enumerations.
     *
     * @return The uuids.
     */
    fun getSavedProfileUUIDs(): Set<UUID>

    /**
     * Run an action that uses a player's profile, then drop the profile from the in-memory cache
     * once no other such action is using it and its writes are saved.
     *
     * The profile is kept while the player is online.
     *
     * @param uuid   The player's UUID.
     * @param action The action.
     */
    fun runWithTransientProfile(uuid: UUID, action: Runnable)

    /**
     * Read a key for many profiles at once, bypassing the in-memory profile cache.
     *
     * This is a blocking operation and must not be called on the main thread. Unlike
     * [Profile.read], it does not load or retain a profile
     * object per uuid, so it is safe to call across the entire playerbase.
     *
     * @param T   The type of the key.
     * @param uuids The uuids.
     * @param key   The key.
     * @return The values, keyed by uuid; uuids with no stored value are omitted.
     */
    fun <T> readAllProfileValues(uuids: Set<UUID>, key: PersistentDataKey<T>): Map<UUID, T>

    /**
     * Read several keys for many profiles at once, bypassing the in-memory profile cache.
     *
     * Loads and retains nothing, exactly as
     * [readAllProfileValues] does, but reads every key stored in
     * the same table in one query rather than making a separate pass per key. This is a blocking
     * operation and must not be called on the main thread.
     *
     * @param uuids The uuids.
     * @param keys  The keys.
     * @return The values, keyed by key and then by uuid; uuids with no stored value are omitted.
     */
    fun readAllProfileValuesForKeys(uuids: Set<UUID>, keys: Collection<PersistentDataKey<*>>): Map<PersistentDataKey<*>, Map<UUID, Any>>

    /**
     * Replace the saved value of a key, only if it is still what the caller expects.
     *
     * The check and the change are one step in the database, so of several servers replacing the
     * same value at once, only one succeeds. The change is saved by the time this returns.
     *
     * This bypasses the in-memory profile cache and the writes waiting to be saved. Only use it for
     * keys that are never written through a [Profile], and read them with [readAllProfileValues].
     *
     * This is a blocking operation and must not be called on the main thread. It throws if the
     * database fails, and the value may have been replaced even so. A retry after a lost connection
     * can also return false for a change that was made. Use values that are never repeated, and
     * read the value back, to tell.
     *
     * @param uuid     The UUID.
     * @param key      The key.
     * @param expected The value to replace, or null if there must be none.
     * @param value    The new value, or null to remove it.
     * @return If the value was replaced.
     */
    fun replaceProfileValue(uuid: UUID, key: PersistentDataKey<String>, expected: String?, value: String?): Boolean

    /**
     * Listen for every value written to a player profile on this server, as it is committed.
     *
     * @param listener Given the player's UUID, the key and the value written.
     */
    fun addProfileWriteListener(listener: (UUID, PersistentDataKey<*>, Any) -> Unit)

    /**
     * Get if profiles are still being carried out of data.yml into the configured data handler.
     *
     * @return If they are.
     */
    fun isMigratingProfiles(): Boolean

    /**
     * Run [action] once profiles have finished being carried out of data.yml.
     *
     * @param action The action.
     */
    fun onProfileMigrationComplete(action: () -> Unit)
}
