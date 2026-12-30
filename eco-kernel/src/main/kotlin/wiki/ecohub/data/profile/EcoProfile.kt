package wiki.ecohub.data.profile

import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.storage.PersistentDataHandler
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.ReentrantReadWriteLock
import java.util.function.UnaryOperator
import kotlin.concurrent.read
import kotlin.concurrent.write

/**
 * The base of eco's profile implementations: caches values in memory and queues writes through the profile writer.
 *
 * @property uuid The profile uuid.
 * @param handler The profile handler that loads and saves it.
 */
open class EcoProfile protected constructor(
    val uuid: UUID,
    private val handler: ProfileHandler
) : Profile {
    private val data = ConcurrentHashMap<PersistentDataKey<*>, Any>()

    private val invalidations = AtomicInteger()

    private val invalidationLock = ReentrantReadWriteLock()

    /**
     * Implementation notes:
     * - `this.data.compute(key) { _, _ ->`: Queued inside compute so writes to the same key reach the writer in the order they land.
     */
    override fun <T : Any> write(key: PersistentDataKey<T>, value: T) {
        this.data.compute(key) { _, _ ->
            handler.profileWriter.write(uuid, key, value)
            value
        }
    }

    /**
     * Implementation notes:
     * - `read(key)`: Load outside compute: a fetch can block, and read() writes to the same map.
     * - `if (result != null)`: Null only if the key was invalidated between the read and the compute; load it again.
     */
    override fun <T : Any> compute(key: PersistentDataKey<T>, function: UnaryOperator<T>): T {
        while (true) {
            read(key)

            @Suppress("UNCHECKED_CAST")
            val result = this.data.computeIfPresent(key) { _, current ->
                val value = function.apply(current as T)
                handler.profileWriter.write(uuid, key, value)
                value
            } as T?

            if (result != null) {
                return result
            }
        }
    }

    /**
     * Implementation notes:
     * - `handler.ensureMigrated(uuid)`: A profile still in data.yml is carried across before it is read, so a read never sees
     *   half a profile. Players are resolved on login instead, off the main thread; this is the
     *   path for everything else - offline lookups, placeholders, admin commands.
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> read(key: PersistentDataKey<T>): T {
        while (true) {
            val value = this.data[key] ?: fetch(key)
            if (value != null) {
                return value as T
            }
        }
    }

    /**
     * Load [key] from the handler into the cache.
     *
     * @return The cached value, or null if the key was invalidated during the fetch.
     */
    private fun <T : Any> fetch(key: PersistentDataKey<T>): Any? {
        handler.ensureMigrated(uuid)

        val invalidationsBeforeFetch = invalidations.get()

        val fetched = handler.profileWriter.pendingValue(uuid, key)
            ?: readStored(key)
            ?: key.defaultValue

        return invalidationLock.read {
            this.data.compute(key) { _, current ->
                current ?: fetched.takeIf { invalidations.get() == invalidationsBeforeFetch }
            }
        }
    }

    private fun <T : Any> readStored(key: PersistentDataKey<T>): T? = storageOf(key).read(uuid, key)

    private fun storageOf(key: PersistentDataKey<*>): PersistentDataHandler =
        if (key.isSavedLocally) handler.localHandler else handler.defaultHandler

    /**
     * Whether the stored value of [key] is still older than the last one written here.
     *
     * Implementation notes:
     * - The writer hands a value to storage before it stops being pending, so checking in this order leaves no gap.
     */
    private fun isUnsaved(key: PersistentDataKey<*>): Boolean =
        handler.profileWriter.isPending(uuid, key) || storageOf(key).hasWritesInFlight(uuid, key)

    /**
     * Drop the cached value of [key], so the next read fetches it from the handler again. A value
     * still waiting to be saved is kept, since the stored one is older.
     */
    override fun invalidate(key: PersistentDataKey<*>) {
        invalidations.incrementAndGet()
        this.data.computeIfPresent(key) { _, value ->
            value.takeIf { isUnsaved(key) }
        }
    }

    /**
     * Drop every cached value that is shared with other servers, keeping the ones only this server
     * stores and the ones still waiting to be saved.
     */
    fun invalidateShared() {
        invalidationLock.write {
            invalidations.incrementAndGet()
            this.data.keys.removeIf { !it.isSavedLocally && !isUnsaved(it) }
        }
    }

    override fun equals(other: Any?): Boolean {
        if (other !is EcoProfile) {
            return false
        }

        return this.uuid == other.uuid
    }

    override fun hashCode(): Int = this.uuid.hashCode()
}
