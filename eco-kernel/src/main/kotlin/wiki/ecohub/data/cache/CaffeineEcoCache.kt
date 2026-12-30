package wiki.ecohub.data.cache

import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.CacheLoader
import com.github.benmanes.caffeine.cache.Caffeine
import com.github.benmanes.caffeine.cache.LoadingCache
import java.time.Duration
import java.util.function.Function

/**
 * Implementation of [EcoCache] backed by Caffeine.
 *
 * This is internal; create caches with [EcoCache.builder] rather than constructing this
 * directly.
 *
 * @constructor Create a new Caffeine-backed cache.
 * @param K The key type.
 * @param V The value type.
 * @param expireAfterWrite  The duration after which entries expire once written, or null for
 *                          no write expiry.
 * @param expireAfterAccess The duration after which entries expire once last accessed, or null
 *                          for no access expiry.
 * @param maxSize           The approximate maximum number of entries, or a negative value for
 *                          no size limit.
 * @param loader            The loader used to compute values for absent keys, or null to leave
 *                          absent keys unloaded.
 */
@Suppress("UNCHECKED_CAST")
open class CaffeineEcoCache<K, V>(
    expireAfterWrite: Duration?,
    expireAfterAccess: Duration?,
    maxSize: Long,
    loader: Function<in K, out V>?
) : EcoCache<K, V> {
    /**
     * The backing Caffeine cache.
     */
    private val cache: Cache<Any, Any>

    /**
     * The backing cache as a [LoadingCache], or null if the cache was built without a loader.
     */
    private val loadingCache: LoadingCache<Any, Any>?

    init {
        val builder = Caffeine.newBuilder()
        if (expireAfterWrite != null) {
            builder.expireAfterWrite(expireAfterWrite)
        }
        if (expireAfterAccess != null) {
            builder.expireAfterAccess(expireAfterAccess)
        }
        if (maxSize >= 0) {
            builder.maximumSize(maxSize)
        }
        if (loader != null) {
            val loading: LoadingCache<Any, Any> = builder.build(CacheLoader { loader.apply(it as K) })
            this.loadingCache = loading
            this.cache = loading
        } else {
            this.loadingCache = null
            this.cache = builder.build()
        }
    }

    override fun get(key: K): V? {
        if (loadingCache != null) {
            return loadingCache.get(checkNotNull(key)) as V?
        }
        return cache.getIfPresent(checkNotNull(key)) as V?
    }

    override fun get(key: K, loader: Function<in K, out V>): V = cache.get(checkNotNull(key)) { loader.apply(it as K) } as V

    override fun put(key: K, value: V) {
        cache.put(checkNotNull(key), checkNotNull(value))
    }

    override fun invalidate(key: K) {
        cache.invalidate(checkNotNull(key))
    }

    override fun invalidateAll() {
        cache.invalidateAll()
    }
}
