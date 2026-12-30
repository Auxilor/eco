package wiki.ecohub.data.profile

import wiki.ecohub.data.PersistentDataKey
import java.util.function.UnaryOperator

/**
 * Persistent data storage interface.
 *
 * Profiles save automatically, so there is no need to save after changes.
 */
interface Profile {
    /**
     * Write a key to persistent data.
     *
     * The value is stored in memory immediately and committed to the underlying
     * data handler asynchronously, so this does not block.
     *
     * @param T     The type of the key.
     * @param key   The key.
     * @param value The value.
     */
    fun <T : Any> write(
        key: PersistentDataKey<T>,
        value: T
    )

    /**
     * Read a key from persistent data.
     *
     * Values are cached in memory once read. The first read of a key may block
     * while the value is fetched from the underlying data handler.
     *
     * @param T   The type of the key.
     * @param key The key.
     * @return The value, or [PersistentDataKey.getDefaultValue] if not found.
     */
    fun <T : Any> read(key: PersistentDataKey<T>): T

    /**
     * Drop the cached value of a key, so the next read fetches it from storage again.
     *
     * Use this to see a value that another server has written to shared storage.
     * A value written on this server that is not saved yet is kept, because it is
     * newer than the stored one.
     *
     * @param key The key.
     */
    fun invalidate(key: PersistentDataKey<*>) {
    }

    /**
     * Atomically replace the value of a key with the result of a function of its current value.
     *
     * Concurrent calls for the same key are serialised, so no update is lost when several
     * threads modify the same key at once. The function may be called more than once and must
     * not access this profile.
     *
     * @param T        The type of the key.
     * @param key      The key.
     * @param function The function, given the current value and returning the new value.
     * @return The new value.
     */
    fun <T : Any> compute(
        key: PersistentDataKey<T>,
        function: UnaryOperator<T>
    ): T {
        synchronized(this) {
            val value = function.apply(read(key))
            write(key, value)
            return value
        }
    }

    /**
     * Atomically add to the value of a numeric key.
     *
     * @param key    The key.
     * @param amount The amount to add, which may be negative.
     * @return The new value.
     * @see compute
     */
    fun add(
        key: PersistentDataKey<Double>,
        amount: Double
    ): Double = compute(key) { value -> value + amount }
}
