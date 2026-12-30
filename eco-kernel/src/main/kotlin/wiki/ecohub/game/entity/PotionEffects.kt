package wiki.ecohub.game.entity

import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType

/**
 * The key of the potion effect type [name], such as `speed`, `SPEED` or `minecraft:speed`, or null if there is none.
 */
@Suppress("DEPRECATION")
fun potionEffectTypeOrNull(name: String): String? =
    (NamespacedKey.fromString(name.lowercase())?.let(Registry.EFFECT::get) ?: PotionEffectType.getByName(name.uppercase()))
        ?.run { key.toString() }

/**
 * A potion effect of [type], such as `minecraft:speed`, or null if there is no such effect type.
 */
fun potionEffectOrNull(
    type: String,
    duration: Int,
    amplifier: Int,
    ambient: Boolean = false,
    particles: Boolean = true,
    icon: Boolean = true
): PotionEffect? {
    val effectType = NamespacedKey.fromString(type.lowercase())?.let(Registry.EFFECT::get) ?: return null
    return PotionEffect(effectType, duration, amplifier, ambient, particles, icon)
}

/**
 * The key of this effect's type, such as `minecraft:speed`.
 */
val PotionEffect.typeKey: String
    get() = type.key.toString()
