package wiki.ecohub.core.platform

import org.bukkit.metadata.FixedMetadataValue

/**
 * Factory to create metadata values for a specific plugin.
 */
fun interface MetadataValueFactory {
    /**
     * Create a metadata value owned by this factory's plugin.
     *
     * @param value The object to store in metadata.
     * @return The metadata value.
     */
    fun create(value: Any): FixedMetadataValue
}
