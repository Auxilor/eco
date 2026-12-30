package wiki.ecohub.game.item

import org.bukkit.NamespacedKey

/**
 * Creates namespaced keys without validating the namespace or key.
 */
class SafeInternalNamespacedKeyFactory {
    /**
     * Create a namespaced key.
     *
     * @param namespace The namespace.
     * @param key The key.
     * @return The namespaced key.
     */
    fun create(namespace: String, key: String): NamespacedKey = NamespacedKey(namespace, key)
}
