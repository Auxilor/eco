package wiki.ecohub.data.profile

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.util.attempt
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Level

/*
The profile writer exists as an optimization to batch writes to the database.

This is necessary because values frequently change multiple times per tick,
and we don't want to write to the database every time a value changes.

Instead, we only commit the last value that was set every interval (default 1 tick).
 */

/**
 * Batches profile writes, committing only the latest value of each key on every save interval.
 *
 * Reads `save-interval` and `autosave-interval` from config.yml.
 *
 * @param plugin The plugin.
 * @param handler The profile handler.
 */
class ProfileWriter(
    private val plugin: EcoPlugin,
    private val handler: ProfileHandler
) {
    private val saveInterval = plugin.configYml.getInt("save-interval").toLong()

    /*
    Only a migration carrying profiles out of a legacy data.yml ever writes to that file, so the
    interval is no longer offered in config.yml -- a server installing eco today has no data.yml
    and never will. Servers that still have the key configured keep their own value.
     */
    private val autosaveInterval =
        (plugin.configYml.getIntOrNull("autosave-interval") ?: DEFAULT_AUTOSAVE_INTERVAL).toLong()
    private val valuesToWrite = ConcurrentHashMap<WriteRequest<*>, Any>()

    /**
     * Called for every value committed, or null if nothing is listening.
     *
     * Runs inside the per-tick drain below, so a listener must not block, do I/O, or throw. This
     * is how the leaderboard service learns about value changes without polling the database.
     */
    @Volatile
    var onWrite: ((UUID, PersistentDataKey<*>, Any) -> Unit)? = null

    private val pendingKeys = ConcurrentHashMap<UUID, MutableSet<PersistentDataKey<*>>>()

    @Volatile
    private var closed = false

    /**
     * Queue a value to be committed on the next save.
     *
     * If the writer has been closed, the value is passed on straight away.
     *
     * @param T The type of the value.
     * @param uuid The profile uuid.
     * @param key The key.
     * @param value The value.
     */
    fun <T : Any> write(uuid: UUID, key: PersistentDataKey<T>, value: T) {
        pendingKeys.compute(uuid) { _, keys ->
            valuesToWrite[WriteRequest(uuid, key)] = value
            (keys ?: ConcurrentHashMap.newKeySet()).apply { add(key) }
        }

        if (closed) {
            flush()
        }
    }

    /**
     * Drain every waiting value for the last time. Anything written afterwards is passed on as it
     * arrives, so a value written during or after the final drain is not left behind.
     */
    fun close() {
        closed = true
        flush()
    }

    /**
     * Whether a value for [key] is waiting to be committed, and so is newer than the stored one.
     */
    fun isPending(uuid: UUID, key: PersistentDataKey<*>): Boolean = valuesToWrite.containsKey(WriteRequest(uuid, key))

    /**
     * Whether any value for [uuid] is waiting to be committed.
     */
    fun hasPending(uuid: UUID): Boolean = pendingKeys.containsKey(uuid)

    /**
     * The value waiting to be committed for [key], or null if there is none.
     */
    fun <T : Any> pendingValue(uuid: UUID, key: PersistentDataKey<T>): T? {
        @Suppress("UNCHECKED_CAST")
        return valuesToWrite[WriteRequest(uuid, key)] as T?
    }

    /**
     * Start committing queued values on the global scheduler every save interval.
     */
    fun startTickingSaves() {
        plugin.scheduler.global().runTimer(delay = 20, repeat = saveInterval) {
            flush()
        }
    }

    /**
     * Pass every waiting value to its data handler.
     *
     * A value is only removed once it has been passed on, and only if nothing replaced it in the
     * meantime, so a newer value written mid-drain waits for the next one instead of being lost.
     * A value that cannot be passed on is logged and dropped, so it cannot hold up the rest.
     */
    @Synchronized
    fun flush() {
        for ((request, value) in valuesToWrite) {
            attempt {
                commit(request, value)
            }.onFailure { e ->
                plugin.logger.log(Level.SEVERE, "Failed to write ${request.key.key} for ${request.uuid}", e)
            }

            valuesToWrite.remove(request, value)
            pendingKeys.computeIfPresent(request.uuid) { _, keys ->
                if (!valuesToWrite.containsKey(request)) {
                    keys.remove(request.key)
                }
                keys.takeIf { it.isNotEmpty() }
            }
        }
    }

    // Implementation notes:
    // - `val migration = handler.liveMigration`: Every key the server writes to during a migration is remembered before it is
    //   written, so that verification leaves it alone. A profile part-way out of data.yml also has two
    //   live stores, so it is written to both: the copy skips what was written here,
    //   and a server that stops mid-copy resumes from a data.yml that has the value
    //   rather than from before it.
    // - `try`: A broken listener must not stop the rest of the queue from being written: the
    //   data itself is already committed above, and losing the drain would lose writes.
    private fun commit(request: WriteRequest<*>, value: Any) {
        val dataHandler = if (request.key.isSavedLocally) handler.localHandler else handler.defaultHandler
        val migration = handler.liveMigration

        migration?.noteWrite(request.uuid, request.key)

        @Suppress("UNCHECKED_CAST")
        dataHandler.write(request.uuid, request.key as PersistentDataKey<Any>, value)

        if (migration?.isMigrating(request.uuid) == true) {
            handler.dataYmlStore.write(request.uuid, request.key, value)
        }

        attempt {
            onWrite?.invoke(request.uuid, request.key, value)
        }.onFailure { e ->
            plugin.logger.log(Level.WARNING, "Failed to notify a listener of a profile write", e)
        }
    }

    /**
     * Implementation notes:
     * - `plugin.scheduler.global().runTimer(autosaveInterval, autosaveInterval)`: data.yml is only ever written to while a migration is carrying profiles out of it: the
     *   dual-write below is what a half-finished copy resumes from on the next boot. Every other
     *   boot has nothing to flush -- eco's own bookkeeping is in the database, and the profiles
     *   are too -- and saving anyway would delete and rewrite the whole file on a timer, which
     *   is what recreated a data.yml an operator had just watched eco retire.
     */
    fun startTickingAutosave() {
        plugin.scheduler.global().runTimer(autosaveInterval, autosaveInterval) {
            if (handler.liveMigration != null) {
                handler.dataYml.save()
            }
        }
    }

    private data class WriteRequest<T>(val uuid: UUID, val key: PersistentDataKey<T>)

    private companion object {
        // 30 minutes, the value config.yml shipped while data.yml was still a live store.
        const val DEFAULT_AUTOSAVE_INTERVAL = 36_000
    }
}

/**
 * Whether values of this key are stored in the local handler rather than the configured one.
 */
val PersistentDataKey<*>.isSavedLocally: Boolean
    get() = this.isLocal || EcoPlugin.getPlugin(this.key.namespace)?.isUsingLocalStorage == true
