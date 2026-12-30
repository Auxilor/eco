@file:Suppress("DEPRECATION", "removal")

package wiki.ecohub.game.item.component

import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.inventory.meta.trim.ArmorTrim
import wiki.ecohub.core.platform.Platform

/**
 * The namespaced key of this trim's material, such as `minecraft:gold`.
 */
val ArmorTrim.materialKey: String
    get() = if (Platform.current.isPaper) {
        Registry.TRIM_MATERIAL.getKeyOrThrow(material).toString()
    } else {
        material.key.toString()
    }

/**
 * The namespaced key of this trim's pattern, such as `minecraft:coast`.
 */
val ArmorTrim.patternKey: String
    get() = if (Platform.current.isPaper) {
        Registry.TRIM_PATTERN.getKeyOrThrow(pattern).toString()
    } else {
        pattern.key.toString()
    }

/**
 * An armor trim of [material] and [pattern], such as `minecraft:gold` and `minecraft:coast`,
 * or null if either is unknown.
 */
fun armorTrimOrNull(material: String, pattern: String): ArmorTrim? {
    val trimMaterial = NamespacedKey.fromString(material.lowercase())?.let(Registry.TRIM_MATERIAL::get) ?: return null
    val trimPattern = NamespacedKey.fromString(pattern.lowercase())?.let(Registry.TRIM_PATTERN::get) ?: return null
    return ArmorTrim(trimMaterial, trimPattern)
}
