package wiki.ecohub.data.cache

import wiki.ecohub.data.cache.EcoCache.Companion.builder
import java.util.function.Function

/**
 * A cache with optional expiry and size-based eviction.
 *
 * Create instances with [builder].
 *
 * @param K The key type.
 * @param V The value type.
 */
interface EcoCache<K, V> {
    /**
     * Get the value for a key.
     *
     * If the cache was built with a loader (see [EcoCacheBuilder.build]), the loader
     * will be used to compute and store a value for keys that are absent. Otherwise, no value is
     * computed and null is returned for absent keys.
     *
     * @param key The key.
     * @return The value, or null if absent and the cache has no loader.
     */
    operator fun get(key: K): V?

    /**
     * Get the value for a key, computing it with the given loader if absent.
     *
     * The loaded value is stored in the cache. This does not use the loader the cache was built with,
     * if any.
     *
     * @param key    The key.
     * @param loader The loader to compute the value with if the key is absent.
     * @return The cached or newly loaded value.
     */
    fun get(key: K, loader: Function<in K, out V>): V

    /**
     * Store a value for a key, replacing any existing value.
     *
     * @param key   The key.
     * @param value The value.
     */
    fun put(key: K, value: V)

    /**
     * Invalidate the entry for a key, if present.
     *
     * @param key The key.
     */
    fun invalidate(key: K)

    /**
     * Invalidate all entries in the cache.
     */
    fun invalidateAll()

    /**
     * Factory for cache builders.
     */
    companion object {
        /**
         * Create a new cache builder.
         *
         * @param K The key type.
         * @param V The value type.
         * @return The builder.
         */
        @JvmStatic
        fun <K, V> builder(): EcoCacheBuilder<K, V> = EcoCacheBuilder()
    }
}
