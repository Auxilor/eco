package wiki.ecohub.core.registry

import org.bukkit.Keyed
import org.bukkit.NamespacedKey

/**
 * The namespaced key of [value].
 *
 * Use this over `value.key` for types that are enums before 1.21.3 and interfaces after it, such as
 * [org.bukkit.Sound], [org.bukkit.block.Biome] and [org.bukkit.attribute.Attribute]. A call made
 * through [Keyed] links on both.
 */
fun keyOf(value: Keyed): NamespacedKey = value.key
