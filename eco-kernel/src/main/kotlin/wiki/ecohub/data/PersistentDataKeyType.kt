package wiki.ecohub.data

import wiki.ecohub.config.Config
import wiki.ecohub.data.storage.DataTypeSerializer
import wiki.ecohub.data.storage.PersistentDataHandler
import java.math.BigDecimal
import java.util.Objects
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * All storable data key types.
 *
 * This is a type-safe enum-like class; instances cannot be created outside of this class,
 * and two types are equal if they share the same name.
 *
 * @param T The type of the stored data.
 * @param name The name.
 */
class PersistentDataKeyType<T>
/**
 * Create new PersistentDataKeyType, registering it in [values].
 */
private constructor(
    /**
     * The name of the key type.
     */
    private val name: String
) {
    /**
     * The serializers for this key type.
     */
    private val serializers: MutableMap<PersistentDataHandler, DataTypeSerializer<T>> = ConcurrentHashMap()

    init {
        VALUES.add(this)
    }

    /**
     * Get the name of the key type.
     *
     * @return The name.
     */
    fun name(): String = name

    /**
     * Register a serializer for this key type, replacing any serializer already
     * registered for the handler.
     *
     * @param handler    The handler.
     * @param serializer The serializer.
     */
    fun registerSerializer(
        handler: PersistentDataHandler,
        serializer: DataTypeSerializer<T>
    ) {
        this.serializers[handler] = serializer
    }

    /**
     * Get the serializer for a handler.
     *
     * @param handler The handler.
     * @return The serializer.
     * @throws NoSuchElementException If no serializer has been registered for the handler.
     */
    fun getSerializer(handler: PersistentDataHandler): DataTypeSerializer<T> = this.serializers[handler] ?: throw NoSuchElementException("No serializer for handler: $handler")

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is PersistentDataKeyType<*>) {
            return false
        }
        return Objects.equals(this.name, other.name)
    }

    override fun hashCode(): Int = Objects.hash(this.name)

    /**
     * The built-in key types and the registry of all types.
     */
    companion object {
        /**
         * The registered key types.
         */
        private val VALUES: MutableList<PersistentDataKeyType<*>> = CopyOnWriteArrayList()

        /**
         * String.
         */
        @JvmField
        val STRING = PersistentDataKeyType<String>("STRING")

        /**
         * Boolean.
         */
        @JvmField
        val BOOLEAN = PersistentDataKeyType<Boolean>("BOOLEAN")

        /**
         * Int.
         */
        @JvmField
        val INT = PersistentDataKeyType<Int>("INT")

        /**
         * Double.
         */
        @JvmField
        val DOUBLE = PersistentDataKeyType<Double>("DOUBLE")

        /**
         * String List.
         */
        @JvmField
        val STRING_LIST = PersistentDataKeyType<List<String>>("STRING_LIST")

        /**
         * Config.
         */
        @JvmField
        val CONFIG = PersistentDataKeyType<Config>("CONFIG")

        /**
         * Big Decimal.
         */
        @JvmField
        val BIG_DECIMAL = PersistentDataKeyType<BigDecimal>("BIG_DECIMAL")

        /**
         * Get all registered [PersistentDataKeyType]s.
         *
         * @return The registered types.
         */
        @JvmStatic
        fun values(): Array<PersistentDataKeyType<*>> = VALUES.toTypedArray()

        /**
         * Get a key type from a name.
         *
         * The lookup is case-insensitive.
         *
         * @param name The name.
         * @return The type, or null if not found.
         */
        @JvmStatic
        fun valueOf(name: String): PersistentDataKeyType<*>? {
            for (type in VALUES) {
                if (type.name.equals(name, ignoreCase = true)) {
                    return type
                }
            }

            return null
        }
    }
}
