@file:JvmName("ExternalDataStoreExtensions")

package wiki.ecohub.data

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Supplier

/**
 * A simple key-value store for data to be stored outside of plugins.
 *
 * The store is static and shared by every plugin, and is not persisted between restarts.
 */
@Suppress("UNCHECKED_CAST")
object ExternalDataStore {
    /**
     * The store.
     */
    private val DATA: MutableMap<String, Any> = ConcurrentHashMap()

    /**
     * The store adapters.
     */
    private val STORE_ADAPTERS: MutableList<ExternalDataStoreObjectAdapter<*, *>> = CopyOnWriteArrayList()

    /**
     * Put data into the store.
     *
     * If a registered [ExternalDataStoreObjectAdapter] accepts the value, the value
     * is converted to its stored form first.
     *
     * @param key   The key.
     * @param value The value.
     */
    @JvmStatic
    fun put(
        key: String,
        value: Any
    ) {
        doPut(key, value)
    }

    /**
     * Put data into the store.
     *
     * @param A     The stored type.
     * @param key   The key.
     * @param value The value.
     */
    private fun <A : Any> doPut(
        key: String,
        value: A
    ) {
        var storedValue: Any = value

        for (unknownAdapter in STORE_ADAPTERS) {
            if (unknownAdapter.getAccessedClass().isInstance(value)) {
                val adapter = unknownAdapter as ExternalDataStoreObjectAdapter<A, *>
                storedValue = checkNotNull(adapter.toStoredObject(value))
                break
            }
        }

        DATA[key] = storedValue
    }

    /**
     * Get data from the store.
     *
     * @param T     The type.
     * @param key   The key.
     * @param clazz The class.
     * @return The value, or null if there is nothing stored under the key or the
     * stored value is not of the given type.
     */
    @JvmStatic
    fun <T> get(
        key: String,
        clazz: Class<T>
    ): T? = doGet<T, Any>(key, clazz)

    /**
     * Get data from the store.
     *
     * @param A     The accessed type.
     * @param S     The stored type.
     * @param key   The key.
     * @param clazz The class.
     * @return The value, or null if there is nothing stored under the key or the
     * stored value is not of the given type.
     */
    private fun <A, S> doGet(
        key: String,
        clazz: Class<A>
    ): A? {
        var value: Any? = DATA[key]

        for (unknownAdapter in STORE_ADAPTERS) {
            if (unknownAdapter.getStoredClass().isInstance(value) && unknownAdapter.getAccessedClass() == clazz) {
                val adapter = unknownAdapter as ExternalDataStoreObjectAdapter<A, S>
                value = adapter.toAccessedObject(value as S)
                break
            }
        }

        return if (clazz.isInstance(value)) {
            clazz.cast(value)
        } else {
            null
        }
    }

    /**
     * Get data from the store, falling back to a default value.
     *
     * @param T            The type.
     * @param key          The key.
     * @param clazz        The class.
     * @param defaultValue The default value.
     * @return The value, or the default value if there is nothing stored under the key
     * or the stored value is not of the given type.
     */
    @JvmStatic
    fun <T> get(
        key: String,
        clazz: Class<T>,
        defaultValue: T
    ): T = get(key, clazz) ?: defaultValue

    /**
     * Get data from the store, falling back to a supplied default value.
     *
     * The supplier is always invoked, even when a stored value is present.
     *
     * @param T            The type.
     * @param key          The key.
     * @param clazz        The class.
     * @param defaultValue The supplier of the default value.
     * @return The value, or the supplied default if there is nothing stored under the key
     * or the stored value is not of the given type.
     */
    @JvmStatic
    fun <T> get(
        key: String,
        clazz: Class<T>,
        defaultValue: Supplier<T>
    ): T = get(key, clazz, defaultValue.get())

    /**
     * Register a new adapter to convert between accessed and stored objects.
     *
     * @param adapter The adapter.
     */
    @JvmStatic
    fun registerAdapter(adapter: ExternalDataStoreObjectAdapter<*, *>) {
        STORE_ADAPTERS.add(adapter)
    }
}

/**
 * Write data to the store.
 *
 * @param key The key.
 * @param value The value.
 * @see ExternalDataStore.put
 */
fun writeExternalData(
    key: String,
    value: Any
) {
    ExternalDataStore.put(key, value)
}

/**
 * Read data of the reified type from the store.
 *
 * @param T The type to read the value as.
 * @param key The key.
 * @return The value, or null if there is nothing stored under the key or the stored value is
 * not of the reified type.
 * @see ExternalDataStore.get
 */
inline fun <reified T> readExternalData(
    key: String
): T? = ExternalDataStore.get(key, T::class.java)

/**
 * Read data of the reified type from the store, falling back to a default value.
 *
 * @param T The type to read the value as.
 * @param key The key.
 * @param default The default value.
 * @return The value, or the default if there is nothing stored under the key or the stored
 * value is not of the reified type.
 * @see ExternalDataStore.get
 */
inline fun <reified T> readExternalData(
    key: String,
    default: T
): T = ExternalDataStore.get(key, T::class.java) ?: default

/**
 * Read data of the reified type from the store, falling back to a supplied default value.
 *
 * The supplier is always invoked, even when a stored value is present.
 *
 * @param T The type to read the value as.
 * @param key The key.
 * @param default The supplier of the default value.
 * @return The value, or the supplied default if there is nothing stored under the key or the
 * stored value is not of the reified type.
 * @see ExternalDataStore.get
 */
inline fun <reified T> readExternalData(
    key: String,
    default: () -> T
): T = readExternalData(key, default())
