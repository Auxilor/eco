package wiki.ecohub.core.platform

import org.bukkit.metadata.FixedMetadataValue
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Creates metadata values owned by a plugin.
 *
 * @param plugin The plugin.
 */
class EcoMetadataValueFactory(private val plugin: EcoPlugin) : MetadataValueFactory {
    override fun create(value: Any): FixedMetadataValue = FixedMetadataValue(plugin, value)
}
