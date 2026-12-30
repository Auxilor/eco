package wiki.ecohub.data.pdc

import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.Eco

/**
 * Persistent data container wrapper that allows for full string (non-namespaced) keys.
 */
interface ExtendedPersistentDataContainer {
    /**
     * Set a key.
     *
     * @param T        The primitive type stored in the container.
     * @param Z        The complex type of the value.
     * @param key      The key.
     * @param dataType The data type.
     * @param value    The value.
     */
    fun <T : Any, Z : Any> set(key: String, dataType: PersistentDataType<T, Z>, value: Z)

    /**
     * Get if there is a key.
     *
     * @param T        The primitive type stored in the container.
     * @param Z        The complex type of the value.
     * @param key      The key.
     * @param dataType The data type.
     * @return If the key is present.
     */
    fun <T : Any, Z : Any> has(key: String, dataType: PersistentDataType<T, Z>): Boolean

    /**
     * Get a value.
     *
     * @param T        The primitive type stored in the container.
     * @param Z        The complex type of the value.
     * @param key      The key.
     * @param dataType The data type.
     * @return The value, or null if not found.
     */
    fun <T : Any, Z : Any> get(key: String, dataType: PersistentDataType<T, Z>): Z?

    /**
     * Get a value or default if not present.
     *
     * @param T            The primitive type stored in the container.
     * @param Z            The complex type of the value.
     * @param key          The key.
     * @param dataType     The data type.
     * @param defaultValue The default value.
     * @return The value, or the default if not found.
     */
    fun <T : Any, Z : Any> getOrDefault(key: String, dataType: PersistentDataType<T, Z>, defaultValue: Z): Z

    /**
     * Get all keys, including namespaced keys.
     *
     * @return The keys.
     */
    fun getAllKeys(): Set<String>

    /**
     * Remove a key.
     *
     * @param key The key.
     */
    fun remove(key: String)

    /**
     * Get the base PDC that this container wraps.
     *
     * @return The base.
     */
    fun getBase(): PersistentDataContainer

    /**
     * Factory for extended containers.
     */
    companion object {
        /**
         * Get an extension for a [PersistentDataContainer] to add non-namespaced keys.
         *
         * @param base The base container.
         * @return The extended container, or the base container itself if it is already extended.
         */
        @JvmStatic
        fun extend(base: PersistentDataContainer): ExtendedPersistentDataContainer {
            if (base is ExtendedPersistentDataContainer) {
                return base
            }

            return Eco.get().adaptPdc(base)
        }

        /**
         * Create a new, empty extended container.
         *
         * @return The extended container.
         */
        @JvmStatic
        fun create(): ExtendedPersistentDataContainer = extend(Eco.get().newPdc())
    }
}
