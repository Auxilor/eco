package wiki.ecohub.data.storage

import wiki.ecohub.core.registry.Registrable
import wiki.ecohub.data.PersistentDataKey
import java.util.Objects
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit
import kotlin.math.max
import wiki.ecohub.util.attempt

/**
 * Handles persistent data.
 *
 * Writes are dispatched to a fixed set of single-threaded executors, and every write to
 * the same key of the same profile goes to the same one, so writes to a key always commit
 * in the order they were made. Reads run on the calling thread.
 */
abstract class PersistentDataHandler
/**
 * Create a new persistent data handler.
 *
 * @param id      The id.
 * @param threads The number of threads to dispatch writes to. Where there is a connection
 *                pool underneath, this should be one below its size, so that a read on the
 *                calling thread always has a connection to take. Values below 1 are raised
 *                to 1. Defaults to [DEFAULT_THREADS].
 */
@JvmOverloads
protected constructor(
    /**
     * The id of the handler.
     */
    private val id: String,
    threads: Int = DEFAULT_THREADS
) : Registrable {
    /**
     * The executors that writes are dispatched to, one thread each.
     *
     * The set is deliberately bounded. An unbounded pool starts a new thread for
     * every queued task, so a bulk write - a mass reset, a data migration - starts
     * one thread per key written, all of them then contending for the same handful
     * of connections.
     */
    private val executors: Array<ExecutorService> = Array(max(a = 1, b = threads)) { Executors.newSingleThreadExecutor() }

    /**
     * The number of submitted writes per uuid that have not finished yet.
     */
    private val writesInFlight = ConcurrentHashMap<UUID, Int>()

    /**
     * The number of submitted writes per key of a profile that have not finished yet.
     */
    private val keyWritesInFlight = ConcurrentHashMap<Pair<UUID, PersistentDataKey<*>>, Int>()

    /**
     * Get the executor that every write to a key of a profile goes to.
     *
     * @param uuid The uuid of the profile.
     * @param key  The key.
     * @return The executor.
     */
    private fun executorFor(
        uuid: UUID,
        key: PersistentDataKey<*>
    ): ExecutorService = executors[Math.floorMod(Objects.hash(uuid, key.key), executors.size)]

    /**
     * Get all UUIDs with saved data for a registered key.
     *
     * This is a blocking operation, and is called on a refresh schedule by the leaderboard
     * service, so implementations must not deserialize stored values. A database-backed handler
     * should project only the UUID column; a handler that already holds its data in memory need
     * only read the keys.
     *
     * A handler that stores each key type separately may skip the types that no
     * [PersistentDataKey] is currently registered for, since
     * nothing can read that data back in any case. A UUID whose only stored data belongs to an
     * unregistered type is therefore not guaranteed to be returned.
     *
     * @return All saved UUIDs.
     */
    abstract fun getSavedUUIDs(): Set<UUID>

    /**
     * Get all UUIDs with saved data, including data that no registered key can read.
     *
     * This is a blocking operation. The default implementation is the same as [getSavedUUIDs], for
     * handlers that do not skip anything there.
     *
     * @return All saved UUIDs.
     */
    open fun getAllSavedUUIDs(): Set<UUID> = getSavedUUIDs()

    /**
     * Get the keys a profile has saved data for, whether or not they are registered.
     *
     * This is a blocking operation. The keys are only for reading and writing the stored data: they
     * are unregistered, and their default value is not of the right type. The default
     * implementation returns none, for handlers that cannot list what they store.
     *
     * @param uuid       The uuid of the profile.
     * @param namespaces The namespaces to get keys from.
     * @return The keys.
     */
    open fun getStoredKeys(uuid: UUID, namespaces: Set<String>): Set<PersistentDataKey<*>> = emptySet()

    /**
     * Save to disk.
     *
     * If write commits to disk, this method does not need to be overridden;
     * the default implementation does nothing.
     *
     * This method is called asynchronously by [save], and on the calling
     * thread by [shutdown] once every write has completed.
     */
    protected open fun doSave() {
    }

    /**
     * Get if the handler should autosave.
     *
     * @return If the handler should autosave. Defaults to true.
     */
    open fun shouldAutosave(): Boolean = true

    /**
     * Save the data.
     *
     * This submits [doSave] to an executor and returns immediately.
     */
    fun save() {
        executors[0].submit(Runnable { doSave() })
    }

    /**
     * Read a key from persistent data.
     *
     * The read runs on the calling thread, and blocks until it completes. Callers that
     * need it off the main thread have to dispatch it themselves.
     *
     * @param T    The type of the key.
     * @param uuid The uuid of the profile to read from.
     * @param key  The key.
     * @return The value, or null if not found or if the read failed.
     */
    fun <T> read(
        uuid: UUID,
        key: PersistentDataKey<T>
    ): T? {
        return attempt {
            key.type.getSerializer(this).readAsync(uuid, key)
        }.getOrElse { e ->
            e.printStackTrace()
            null
        }
    }

    /**
     * Read a key for many profiles at once.
     *
     * The default implementation reads each UUID individually; handlers backed by a database
     * should override this with a single query, as it is called on a refresh schedule by the
     * leaderboard service.
     *
     * UUIDs with no stored value are omitted from the result rather than mapped to the key's
     * default, so callers can tell "absent" from "stored default". For a list-typed key, a UUID
     * with no stored entries counts as having no stored value and is omitted too, rather than
     * being mapped to an empty list; every implementation must agree on this, so that readAll
     * means the same thing regardless of the storage backend.
     *
     * [read] returns null both for "not found" and for "the read failed", so the default
     * implementation reports a failed read as an absent UUID.
     *
     * Implementation notes:
     * - `if (value is Collection<*> && value.isEmpty())`: A list-typed key with no stored entries deserializes to an empty collection rather
     *   than to null, and the database-backed overrides omit such a UUID, so it is omitted
     *   here too.
     *
     * @param T     The type of the key.
     * @param uuids The uuids to read.
     * @param key   The key.
     * @return The values, keyed by uuid.
     */
    open fun <T> readAll(
        uuids: Set<UUID>,
        key: PersistentDataKey<T>
    ): Map<UUID, T> {
        val values = HashMap<UUID, T>()

        for (uuid in uuids) {
            val value = read(uuid, key) ?: continue

            if (value !is Collection<*> || value.isNotEmpty()) {
                values[uuid] = value
            }
        }

        return values
    }

    /**
     * Read several keys for many profiles at once.
     *
     * The default implementation calls [readAll] once per key. Handlers backed by a
     * database should override this to read every key stored in the same table in one query, as
     * the leaderboard service calls it with every ranked key on the server at once; reading them
     * one key at a time makes as many passes over the table as there are leaderboards.
     *
     * The contract matches [readAll] exactly, so the two can never disagree: UUIDs with no
     * stored value for a key are omitted from that key's map rather than mapped to the key's
     * default, and a list-typed key with no stored entries counts as having no stored value.
     * Every requested key is present in the returned map, mapping to an empty map if no profile
     * has a stored value for it.
     *
     * @param uuids The uuids to read.
     * @param keys  The keys to read.
     * @return The values, keyed by key and then by uuid.
     */
    @Suppress("UNCHECKED_CAST")
    open fun readAllKeys(
        uuids: Set<UUID>,
        keys: Collection<PersistentDataKey<*>>
    ): Map<PersistentDataKey<*>, Map<UUID, Any>> {
        val values = HashMap<PersistentDataKey<*>, Map<UUID, Any>>()

        for (key in keys) {
            values[key] = HashMap(this.readAll(uuids, key as PersistentDataKey<Any>))
        }

        return values
    }

    /**
     * Write a key to persistent data.
     *
     * The write is submitted to the executor and this method returns immediately,
     * without waiting for it to complete.
     *
     * @param T     The type of the key.
     * @param uuid  The uuid of the profile to write to.
     * @param key   The key.
     * @param value The value.
     */
    fun <T> write(
        uuid: UUID,
        key: PersistentDataKey<T>,
        value: T
    ) {
        val serializer = key.type.getSerializer(this)
        startWrite(uuid, key)

        try {
            executorFor(uuid, key).submit(
                Runnable {
                    try {
                        serializer.writeAsync(uuid, key, value)
                    } finally {
                        finishWrite(uuid, key)
                    }
                }
            )
        } catch (e: RejectedExecutionException) {
            finishWrite(uuid, key)
            throw e
        }
    }

    /**
     * Replace the stored value of a key in one step, only if it is still [expected].
     *
     * Runs on the calling thread, and blocks until the change is stored. It does not wait for
     * writes submitted with [write].
     *
     * @param uuid     The uuid of the profile.
     * @param key      The key.
     * @param expected The value to replace, or null if there must be none.
     * @param value    The new value, or null to remove it.
     * @return If the value was replaced.
     * @throws UnsupportedOperationException If the handler cannot do this.
     */
    open fun replace(uuid: UUID, key: PersistentDataKey<String>, expected: String?, value: String?): Boolean =
        throw UnsupportedOperationException("The $id data handler cannot replace values")

    /**
     * Whether a write for a profile has been submitted and has not finished yet.
     *
     * @param uuid The uuid of the profile.
     * @return If a write is in flight.
     */
    fun hasWritesInFlight(uuid: UUID): Boolean = writesInFlight.containsKey(uuid)

    /**
     * Whether a write for a key of a profile has been submitted and has not finished yet, so the
     * stored value is older than the one submitted.
     *
     * @param uuid The uuid of the profile.
     * @param key  The key.
     * @return If a write is in flight.
     */
    fun hasWritesInFlight(uuid: UUID, key: PersistentDataKey<*>): Boolean =
        keyWritesInFlight.containsKey(uuid to key)

    private fun startWrite(uuid: UUID, key: PersistentDataKey<*>) {
        writesInFlight.merge(uuid, 1) { first, second -> first + second }
        keyWritesInFlight.merge(uuid to key, 1) { first, second -> first + second }
    }

    private fun finishWrite(uuid: UUID, key: PersistentDataKey<*>) {
        keyWritesInFlight.computeIfPresent(uuid to key) { _, count -> (count - 1).takeIf { it > 0 } }
        writesInFlight.computeIfPresent(uuid) { _, count -> (count - 1).takeIf { it > 0 } }
    }

    /**
     * Block until every write submitted before this call has finished, so that a read of many
     * profiles made afterwards does not miss them.
     *
     * Must not be called on the main thread, or from inside a write. Returns straight away for a
     * handler that has been shut down.
     */
    fun awaitSubmittedWrites() {
        executors
            .mapNotNull { executor ->
                runCatching { CompletableFuture.runAsync({}, executor) }
                    .getOrElse { e -> if (e is RejectedExecutionException) null else throw e }
            }
            .forEach { it.join() }
    }

    /**
     * Serialize profile.
     *
     * The keys are read in parallel, but this method blocks until every read has
     * completed. Keys with no stored value are omitted from the result.
     *
     * @param uuid The uuid to serialize.
     * @param keys The keys to serialize.
     * @return The serialized data.
     */
    fun serializeProfile(
        uuid: UUID,
        keys: Set<PersistentDataKey<*>>
    ): SerializedProfile {
        val futures = keys.associateWith { key ->
            CompletableFuture.supplyAsync({ read(uuid, key) }, executorFor(uuid, key))
        }

        val data = futures.entries
            .mapNotNull { (key, future) -> future.join()?.let { key to it } }
            .toMap()

        return SerializedProfile(uuid, data)
    }

    /**
     * Load profile data, writing every entry of the serialized profile into this handler.
     *
     * The writes are submitted asynchronously; use [shutdown] to await them.
     *
     * Implementation notes:
     * - `write(profile.uuid, key as PersistentDataKey<Any>, value)`: This cast is safe because the data is serialized
     *
     * @param profile The profile.
     */
    @Suppress("UNCHECKED_CAST")
    fun loadSerializedProfile(profile: SerializedProfile) {
        for ((key, value) in profile.data) {
            write(profile.uuid, key as PersistentDataKey<Any>, value)
        }
    }

    /**
     * Save and shutdown the handler.
     *
     * Blocks until every submitted read and write has completed, then calls
     * [doSave] on the calling thread, so the save includes every write. If the
     * handler has already been shut down, only the save is performed.
     *
     * @throws InterruptedException If the writes could not be awaited.
     */
    @Throws(InterruptedException::class)
    fun shutdown() {
        for (executor in executors) {
            executor.shutdown()
        }

        for (executor in executors) {
            while (!executor.awaitTermination(2, TimeUnit.MINUTES)) Unit
        }

        doSave()
    }

    final override fun getID(): String = id

    /**
     * Shared defaults.
     */
    companion object {
        /**
         * The number of threads to dispatch writes to when the handler doesn't specify one.
         */
        const val DEFAULT_THREADS = 8
    }
}
