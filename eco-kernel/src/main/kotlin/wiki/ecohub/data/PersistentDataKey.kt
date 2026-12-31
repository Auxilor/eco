package wiki.ecohub.data

import org.bukkit.NamespacedKey
import wiki.ecohub.core.Eco
import java.util.Objects

/**
 * A persistent data key is a key with a type that can be stored about an offline player.
 *
 * Keys are registered on construction, unless they are made with [unregistered]. Two keys are
 * equal if they share the same [NamespacedKey].
 *
 * @param T The type of the data.
 * @property key          The key.
 * @property type         The data type.
 * @property defaultValue The default value.
 * @property isLocal      If the key uses local storage rather than the server's
 *                        configured data handler. Defaults to false, saving with the
 *                        server's configured data handler.
 * @param isRegistered    If the key is registered.
 */
class PersistentDataKey<T> private constructor(
    /**
     * The key of the persistent data value.
     */
    val key: NamespacedKey,
    /**
     * The persistent data key type.
     */
    val type: PersistentDataKeyType<T>,
    /**
     * The default value for the key.
     */
    val defaultValue: T,
    /**
     * If the key uses local storage.
     */
    val isLocal: Boolean,
    isRegistered: Boolean
) {
    init {
        if (isRegistered) {
            Eco.get().registerPersistentKey(this)
        }
    }

    /**
     * Create a new Persistent Data Key.
     *
     * Creating a key automatically registers it, see [values].
     */
    @JvmOverloads
    constructor(
        key: NamespacedKey,
        type: PersistentDataKeyType<T>,
        defaultValue: T,
        isLocal: Boolean = false
    ) : this(key, type, defaultValue, isLocal, isRegistered = true)

    override fun toString(): String = "PersistentDataKey{key=$key, defaultValue=${Objects.toString(defaultValue)}, type=$type}"

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is PersistentDataKey<*>) {
            return false
        }
        return Objects.equals(this.key, other.key)
    }

    override fun hashCode(): Int = Objects.hash(this.key)

    /**
     * Access to every registered key, and creation of unregistered ones.
     */
    companion object {
        /**
         * Create a key without registering it.
         *
         * Registered keys are kept until the server stops. Use this for keys named after something
         * without a limit, such as a number a player chooses, so they do not build up in memory.
         *
         * An unregistered key reads and writes like any other, but nothing that goes through the
         * registered keys knows about it: it is not in [values], a cached value is not refreshed
         * when another server changes it, and it is only carried over when the data handler changes
         * if the plugin sets `migrate-all-keys: true` in its eco.yml. Even then it is not carried
         * out of data.yml, which does not record the type of a value.
         *
         * @param T            The type of the data.
         * @param key          The key.
         * @param type         The data type.
         * @param defaultValue The default value.
         * @param isLocal      If the key uses local storage.
         * @return The key.
         */
        @JvmStatic
        @JvmOverloads
        fun <T> unregistered(
            key: NamespacedKey,
            type: PersistentDataKeyType<T>,
            defaultValue: T,
            isLocal: Boolean = false
        ): PersistentDataKey<T> = PersistentDataKey(key, type, defaultValue, isLocal, isRegistered = false)

        /**
         * Get all registered persistent data keys.
         *
         * @return The keys.
         */
        @JvmStatic
        fun values(): Set<PersistentDataKey<*>> = Eco.get().getPersistentDataKeys()
    }
}
