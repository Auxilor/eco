package wiki.ecohub.data.storage

import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.util.UUID

/**
 * Handles data read/write for a [PersistentDataKeyType] for a specific
 * data handler.
 *
 * Writes are always invoked on [PersistentDataHandler]'s executor; reads are
 * invoked on whichever thread called for them. Both may block.
 *
 * @param T The type of data.
 */
interface DataTypeSerializer<T> {
    /**
     * Read a value, on the data handler's executor.
     *
     * @param uuid The uuid of the profile to read from.
     * @param key  The key.
     * @return The value, or null if no value is stored for the key.
     */
    fun readAsync(
        uuid: UUID,
        key: PersistentDataKey<T>
    ): T?

    /**
     * Write a value, on the data handler's executor.
     *
     * @param uuid  The uuid of the profile to write to.
     * @param key   The key.
     * @param value The value.
     */
    fun writeAsync(
        uuid: UUID,
        key: PersistentDataKey<T>,
        value: T
    )
}
