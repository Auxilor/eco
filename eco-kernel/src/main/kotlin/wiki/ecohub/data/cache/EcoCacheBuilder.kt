package wiki.ecohub.data.cache

import java.time.Duration
import java.util.function.Function

/**
 * Builder for [EcoCache].
 *
 * Obtain an instance with [EcoCache.builder]. All settings are optional; a cache built
 * without any settings is unbounded and never expires.
 *
 * @param K The key type.
 * @param V The value type.
 */
class EcoCacheBuilder<K, V> {
    /**
     * The duration after which entries expire once written, or null for no write expiry.
     */
    private var expireAfterWrite: Duration? = null

    /**
     * The duration after which entries expire once last accessed, or null for no access expiry.
     */
    private var expireAfterAccess: Duration? = null

    /**
     * The maximum number of entries, or a negative value for no size limit.
     */
    private var maxSize: Long = -1

    /**
     * Expire entries after the given duration has elapsed since they were last written.
     *
     * @param duration The duration.
     * @return This builder.
     */
    fun expireAfterWrite(duration: Duration): EcoCacheBuilder<K, V> {
        this.expireAfterWrite = duration
        return this
    }

    /**
     * Expire entries after the given duration has elapsed since they were last read or written.
     *
     * @param duration The duration.
     * @return This builder.
     */
    fun expireAfterAccess(duration: Duration): EcoCacheBuilder<K, V> {
        this.expireAfterAccess = duration
        return this
    }

    /**
     * Limit the cache to approximately the given number of entries, evicting entries once it is
     * exceeded.
     *
     * A negative size means no limit is applied.
     *
     * @param size The maximum size.
     * @return This builder.
     */
    fun maxSize(size: Long): EcoCacheBuilder<K, V> {
        this.maxSize = size
        return this
    }

    /**
     * Build a cache with no loader.
     *
     * [EcoCache.get] will return null for absent keys.
     *
     * @return The built cache.
     */
    fun build(): EcoCache<K, V> = CaffeineEcoCache(expireAfterWrite, expireAfterAccess, maxSize, null)

    /**
     * Build a cache backed by a loader.
     *
     * [EcoCache.get] will compute and store a value with the loader for absent keys.
     *
     * @param loader The loader.
     * @return The built cache.
     */
    fun build(loader: Function<in K, out V>): EcoCache<K, V> = CaffeineEcoCache(expireAfterWrite, expireAfterAccess, maxSize, loader)
}
