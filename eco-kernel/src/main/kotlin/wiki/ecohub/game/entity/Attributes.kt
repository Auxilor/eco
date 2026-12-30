package wiki.ecohub.game.entity

import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.attribute.Attribute
import wiki.ecohub.core.plugin.startup.Prerequisite

private val LEGACY_ATTRIBUTE_PREFIXES = listOf("generic.", "player.", "zombie.")

/**
 * The attribute with [key], such as `minecraft:max_health`, or null if there is none.
 *
 * Before 1.21.2 attribute keys have a `generic.`, `player.` or `zombie.` prefix, such as
 * `minecraft:generic.max_health`. On those servers each prefix is also tried, so the current keys
 * work on every supported version.
 */
fun attributeOf(key: String): Attribute? {
    val namespacedKey = NamespacedKey.fromString(key) ?: return null
    Registry.ATTRIBUTE.get(namespacedKey)?.let { return it }

    if (Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet) {
        return null
    }

    return LEGACY_ATTRIBUTE_PREFIXES.firstNotNullOfOrNull { prefix ->
        Registry.ATTRIBUTE.get(NamespacedKey(namespacedKey.namespace, prefix + namespacedKey.key))
    }
}
