package wiki.ecohub.data

import org.bukkit.NamespacedKey
import java.util.concurrent.ConcurrentHashMap

/**
 * The registry of every persistent data key known to the server.
 *
 * Safe to read from any thread.
 */
object KeyRegistry {
    // Concurrent because cross-server sync looks keys up from its own thread while plugins may
    // still be registering theirs.
    private val registry = ConcurrentHashMap<NamespacedKey, PersistentDataKey<*>>()

    /**
     * Register a key, replacing any key with the same namespaced key.
     *
     * @param key The key.
     * @throws IllegalArgumentException If the key has no default value.
     */
    fun registerKey(key: PersistentDataKey<*>) {
        requireNotNull(key.defaultValue) { "Default value cannot be null!" }

        this.registry[key.key] = key
    }

    /**
     * Get every registered key.
     *
     * @return A snapshot of the keys.
     */
    fun getRegisteredKeys(): Set<PersistentDataKey<*>> = registry.values.toSet()

    /**
     * Get the registered key for a namespaced key.
     *
     * @param key The namespaced key.
     * @return The key, or null if none is registered.
     */
    fun getKey(key: NamespacedKey): PersistentDataKey<*>? = registry[key]
}
