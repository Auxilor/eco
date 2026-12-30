package wiki.ecohub.core

import org.bukkit.enchantments.Enchantment
import wiki.ecohub.game.item.enchant.enchantmentOrNull

/**
 * Get an enum constant by name, or null if there is none.
 *
 * @param T The enum type.
 * @param name The exact name of the constant.
 * @return The constant, or null.
 */
inline fun <reified T : Enum<T>> enumValueOfOrNull(name: String): T? {
    return try {
        enumValueOf<T>(name)
    } catch (_: IllegalArgumentException) {
        null
    }
}

// 1.21 compat
/**
 * Get an enchantment by key.
 *
 * An ID without a namespace is read as `minecraft:`.
 *
 * @param id The enchantment key.
 * @return The enchantment, or null if there is none or [id] is not a valid key, such as an empty one.
 */
fun getEnchantment(id: String): Enchantment? = if (id.isEmpty()) null else enchantmentOrNull(id)
