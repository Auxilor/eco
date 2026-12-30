package wiki.ecohub.core.platform

import org.bukkit.metadata.FixedMetadataValue
import org.bukkit.metadata.Metadatable
import wiki.ecohub.core.plugin

/**
 * The value this plugin attached under [key] until the server stops, or null if there is none.
 */
fun Metadatable.getPluginMetadata(key: String): Any? =
    getMetadata(key).firstOrNull { it.owningPlugin == plugin }?.value()

/**
 * Attach [value] under [key] for this plugin until the server stops.
 */
fun Metadatable.setPluginMetadata(key: String, value: Any) {
    setMetadata(key, FixedMetadataValue(plugin, value))
}

/**
 * Remove the value this plugin attached under [key].
 */
fun Metadatable.removePluginMetadata(key: String) {
    removeMetadata(key, plugin)
}
