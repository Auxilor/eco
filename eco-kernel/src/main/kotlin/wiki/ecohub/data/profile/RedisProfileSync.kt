package wiki.ecohub.data.profile

import org.bukkit.NamespacedKey
import redis.clients.jedis.JedisPubSub
import wiki.ecohub.data.KeyRegistry
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.storage.RedisPersistentDataHandler
import wiki.ecohub.util.attempt
import java.util.UUID
import java.util.logging.Level
import java.util.logging.Logger

/**
 * The profiles that cross-server sync keeps fresh.
 */
interface SyncedProfiles {
    /**
     * Drop the cached value of [key] for [uuid], if that profile is loaded.
     */
    fun invalidate(uuid: UUID, key: PersistentDataKey<*>)

    /**
     * Drop every cached value shared with other servers, on every loaded profile.
     */
    fun invalidateAllShared()

    /**
     * Whether this server has a value for [key] waiting to be saved, which is newer than the one
     * another server just stored.
     */
    fun isPending(uuid: UUID, key: PersistentDataKey<*>): Boolean

    /**
     * Called with the value another server stored, so that anything watching writes - the
     * leaderboards - sees changes made anywhere on the network.
     */
    fun onRemoteWrite(uuid: UUID, key: PersistentDataKey<*>, value: Any)
}

/**
 * Keeps cached profile data fresh across servers sharing one Redis.
 *
 * Every write the handler commits is announced in the same transaction, so a server that hears the
 * announcement always reads the new value. Pub/sub does not queue messages for a subscriber that
 * is not connected, so after reconnecting every shared cached value is dropped: anything could
 * have changed in the gap.
 *
 * Two servers writing the same key at once still resolve by whichever saves last. This keeps reads
 * fresh; it does not merge concurrent changes.
 */
class RedisProfileSync(
    private val redis: RedisPersistentDataHandler,
    private val serverId: String,
    private val profiles: SyncedProfiles,
    private val logger: Logger,
    private val initialBackoffMillis: Long = 1_000,
    private val maxBackoffMillis: Long = 30_000
) {
    @Volatile
    private var running = false

    @Volatile
    private var subscriber: Subscriber? = null

    private var thread: Thread? = null

    /**
     * Whether the subscription is currently connected.
     */
    @Volatile
    var isSubscribed = false
        private set

    /**
     * Start listening for sync messages on a daemon thread and announce this server's writes.
     *
     * @throws IllegalStateException If sync is already running.
     */
    fun start() {
        check(!running) { "Sync is already running" }

        running = true
        redis.syncSender = serverId

        thread = Thread(::run, "eco-redis-sync").apply {
            isDaemon = true
            start()
        }
    }

    /**
     * Stop listening and stop announcing writes.
     */
    fun stop() {
        stopListening()
        redis.syncSender = null
    }

    /**
     * Stop receiving other servers' writes, while this server's own writes are still announced
     * until [stop], so writes queued during shutdown still invalidate other servers' caches.
     */
    fun stopListening() {
        if (!running) {
            return
        }

        running = false

        runCatching { subscriber?.takeIf { it.isSubscribed }?.unsubscribe() }

        thread?.interrupt()
        thread?.join(STOP_TIMEOUT_MILLIS)
        thread = null
        isSubscribed = false
    }

    // Implementation notes:
    // - `if (connectedBefore)`: Anything could have changed while no messages were arriving.
    private fun run() {
        var backoff = initialBackoffMillis
        var connectedBefore = false
        var warned = false

        while (running) {
            val subscriber = Subscriber {
                if (connectedBefore) {
                    profiles.invalidateAllShared()
                }

                if (warned) {
                    logger.info("Reconnected to Redis for cross-server sync")
                }

                connectedBefore = true
                warned = false
                backoff = initialBackoffMillis
            }

            this.subscriber = subscriber

            try {
                attempt { redis.withConnection { it.subscribe(subscriber, redis.syncChannel) } }.onFailure { e ->
                    if (running && !warned) {
                        logger.log(Level.WARNING, "Lost connection to Redis for cross-server sync, retrying", e)
                        warned = true
                    }
                }
            } finally {
                isSubscribed = false
            }

            if (!running || !waitFor(backoff)) {
                break
            }

            backoff = (backoff * 2).coerceAtMost(maxBackoffMillis)
        }
    }

    private fun waitFor(millis: Long): Boolean =
        try {
            Thread.sleep(millis)
            true
        } catch (_: InterruptedException) {
            false
        }

    // Implementation notes:
    // - `if (profiles.isPending(uuid, key))`: The value waiting here is newer, and overwrites the one just stored when it is saved.
    private fun handle(message: String) {
        val (sender, uuid, field) = ProfileSyncMessage.parse(message) ?: return

        if (sender == serverId) {
            return
        }

        val namespacedKey = NamespacedKey.fromString(field) ?: return
        val key = KeyRegistry.getKey(namespacedKey) ?: return

        if (profiles.isPending(uuid, key)) {
            return
        }

        profiles.invalidate(uuid, key)

        val value = redis.read(uuid, key) ?: return
        profiles.onRemoteWrite(uuid, key, value)
    }

    private inner class Subscriber(
        private val onConnected: () -> Unit
    ) : JedisPubSub() {
        override fun onSubscribe(channel: String, subscribedChannels: Int) {
            this@RedisProfileSync.isSubscribed = true
            onConnected()
        }

        /**
         * Implementation notes:
         * - `try`: One bad message must not end the subscription.
         */
        override fun onMessage(channel: String, message: String) {
            attempt {
                handle(message)
            }.onFailure { e ->
                logger.log(Level.WARNING, "Failed to apply a cross-server sync message", e)
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
