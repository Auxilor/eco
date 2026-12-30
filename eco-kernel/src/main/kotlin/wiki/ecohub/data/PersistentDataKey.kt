package wiki.ecohub.data

import org.bukkit.NamespacedKey
import wiki.ecohub.core.Eco
import java.util.Objects

/**
 * A persistent data key is a key with a type that can be stored about an offline player.
 *
 * Keys are registered on construction, and two keys are equal if they share the same
 * [NamespacedKey].
 *
 * @param T The type of the data.
 * @property key          The key.
 * @property type         The data type.
 * @property defaultValue The default value.
 * @property isLocal      If the key uses local storage rather than the server's
 *                        configured data handler. Defaults to false, saving with the
 *                        server's configured data handler.
 */
class PersistentDataKey<T>
/**
 * Create a new Persistent Data Key.
 *
 * Creating a key automatically registers it, see [values].
 */
@JvmOverloads
constructor(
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
    val isLocal: Boolean = false
) {
    init {
        Eco.get().registerPersistentKey(this)
    }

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
     * Access to every registered key.
     */
    companion object {
        /**
         * Get all registered persistent data keys.
         *
         * @return The keys.
         */
        @JvmStatic
        fun values(): Set<PersistentDataKey<*>> = Eco.get().getPersistentDataKeys()
    }
}
