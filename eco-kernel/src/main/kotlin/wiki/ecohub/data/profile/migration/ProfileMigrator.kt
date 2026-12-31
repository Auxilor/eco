package wiki.ecohub.data.profile.migration

import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.storage.PersistentDataHandler

private const val STORED_KEY_CHUNK = 100

/**
 * Copy every profile [from] holds into [to], for [keys] and every other key stored in
 * [allKeysNamespaces].
 *
 * The other keys are looked up for each profile, as there may be any number of them across all
 * profiles. They are copied a few at a time, so one profile never has to fit in memory.
 *
 * Free of the plugin so that it can be tested against a real pair of handlers; the logging is a
 * callback for the same reason.
 */
fun migrateProfiles(
    from: PersistentDataHandler,
    to: PersistentDataHandler,
    keys: Set<PersistentDataKey<*>>,
    allKeysNamespaces: Set<String> = emptySet(),
    log: (String) -> Unit
) {
    log("Keys to migrate: ${keys.map { it.key }.joinToString(", ")}")
    log("Loading profile UUIDs from ${from.getID()}...")
    log("This step may take a while depending on the size of your database.")

    val uuids = if (allKeysNamespaces.isEmpty()) from.getSavedUUIDs() else from.getAllSavedUUIDs()

    log("Found ${uuids.size} profiles to migrate")

    for ((index, uuid) in uuids.withIndex()) {
        log("(${index + 1}/${uuids.size}) Migrating $uuid")
        to.loadSerializedProfile(from.serializeProfile(uuid, keys))

        if (allKeysNamespaces.isNotEmpty()) {
            for (chunk in (from.getStoredKeys(uuid, allKeysNamespaces) - keys).chunked(STORED_KEY_CHUNK)) {
                to.loadSerializedProfile(from.serializeProfile(uuid, chunk.toSet()))
                to.awaitSubmittedWrites()
            }
        }
    }
}
