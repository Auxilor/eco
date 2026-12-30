package wiki.ecohub.core.platform

import org.bukkit.NamespacedKey
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Creates namespaced keys in a plugin's namespace.
 *
 * @param plugin The plugin.
 */
class EcoNamespacedKeyFactory(private val plugin: EcoPlugin) : NamespacedKeyFactory {
    override fun create(key: String): NamespacedKey = NamespacedKey(plugin.getID(), key)
}
