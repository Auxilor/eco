package wiki.ecohub.core.platform

import org.bukkit.NamespacedKey
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Factory to create [NamespacedKey]s for a plugin.
 */
fun interface NamespacedKeyFactory {
    /**
     * Create a [NamespacedKey] in the namespace of this factory's
     * [EcoPlugin].
     *
     * @param key The key in the [NamespacedKey].
     * @return The created [NamespacedKey].
     */
    fun create(key: String): NamespacedKey
}
