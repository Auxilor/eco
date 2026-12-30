@file:Suppress("DEPRECATION", "removal")

package wiki.ecohub.game.item.enchant

import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.enchantments.Enchantment
import wiki.ecohub.core.platform.Platform

/**
 * The namespaced key of this enchantment, such as `minecraft:sharpness`.
 */
val Enchantment.keyString: String
    get() = if (Platform.current.isPaper) {
        Registry.ENCHANTMENT.getKeyOrThrow(this).toString()
    } else {
        key.toString()
    }

/**
 * The key without its namespace, such as `sharpness`.
 */
val Enchantment.keyPath: String
    get() = keyString.substringAfter(':')

/** @see CustomEnchantments.getCustomEnchantment */
val Enchantment.customEnchantment: CustomEnchantment?
    get() = CustomEnchantments.getCustomEnchantment(this)

/**
 * The enchantment with [key], such as `minecraft:sharpness`, or null if there is none.
 */
fun enchantmentOrNull(key: String): Enchantment? =
    NamespacedKey.fromString(key.lowercase())?.let(Registry.ENCHANTMENT::get)

/**
 * The enchantment with [key], such as `minecraft:sharpness`.
 *
 * @throws IllegalArgumentException If there is no enchantment with [key].
 */
fun enchantmentOf(key: String): Enchantment =
    requireNotNull(enchantmentOrNull(key)) { "Unknown enchantment: $key" }
