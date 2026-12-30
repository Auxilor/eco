@file:JvmName("NamespacedKeyUtilsExtensions")

package wiki.ecohub.core.platform

import org.bukkit.NamespacedKey
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Utilities / API methods for [NamespacedKey]s.
 */
object NamespacedKeyUtils {
    /**
     * Create a [NamespacedKey] in the `eco` namespace.
     *
     * @param string The key, without a namespace.
     * @return The key.
     */
    @JvmStatic
    fun createEcoKey(string: String): NamespacedKey = create(namespace = "eco", key = string)

    /**
     * Create a [NamespacedKey] with any namespace and key.
     *
     * @param namespace The namespace.
     * @param key       The key.
     * @return The key.
     */
    @JvmStatic
    fun create(
        namespace: String,
        key: String
    ): NamespacedKey {
        return Eco.get().createNamespacedKey(
            namespace,
            key
        )
    }

    /**
     * Create a [NamespacedKey] from a string.
     *
     * The string is split around the first colon into a namespace and a key.
     *
     * Preferred over [NamespacedKey.fromString] for performance reasons.
     *
     * @param string The string, in `namespace:key` form.
     * @return The key.
     * @throws NullPointerException If the string does not contain a colon.
     */
    @JvmStatic
    fun fromString(string: String): NamespacedKey = fromStringOrNull(string) ?: throw NullPointerException("Invalid namespaced key: $string")

    /**
     * Create a [NamespacedKey] from a string.
     *
     * The string is split around the first colon into a namespace and a key.
     *
     * Preferred over [NamespacedKey.fromString] for performance reasons.
     *
     * @param string The string, in `namespace:key` form.
     * @return The key, or null if the string does not contain a colon.
     */
    @JvmStatic
    fun fromStringOrNull(string: String): NamespacedKey? {
        val index = string.indexOf(":")

        if (index < 0) {
            return null
        }

        return create(
            string.substring(startIndex = 0, endIndex = index),
            key = string.substring(index + 1)
        )
    }
}

/**
 * Create a NamespacedKey by splitting a string around its first colon, where the part before
 * the colon is the namespace and everything after it is the key.
 *
 * @param string The string, in `namespace:key` form.
 * @return The key.
 * @throws NullPointerException If the string contains no colon.
 * @see NamespacedKeyUtils.fromString
 */
fun namespacedKeyOf(string: String) =
    NamespacedKeyUtils.fromString(string)

/**
 * Create a NamespacedKey by splitting a string around its first colon, returning null instead
 * of throwing if the string is not a valid key.
 *
 * @param string The string, in `namespace:key` form.
 * @return The key, or null if the string contains no colon.
 * @see NamespacedKeyUtils.fromStringOrNull
 */
fun safeNamespacedKeyOf(string: String) =
    NamespacedKeyUtils.fromStringOrNull(string)

/**
 * Create a NamespacedKey from an explicit namespace and key.
 *
 * @param namespace The namespace.
 * @param key       The key.
 * @return The key.
 * @see NamespacedKeyUtils.create
 */
fun namespacedKeyOf(namespace: String, key: String) =
    NamespacedKeyUtils.create(namespace, key)

/**
 * Create a NamespacedKey in a plugin's own namespace.
 *
 * @param plugin The plugin whose namespace to use.
 * @param key    The key.
 * @return The key.
 * @see EcoPlugin.createNamespacedKey
 */
fun namespacedKeyOf(plugin: EcoPlugin, key: String) =
    plugin.createNamespacedKey(key)
