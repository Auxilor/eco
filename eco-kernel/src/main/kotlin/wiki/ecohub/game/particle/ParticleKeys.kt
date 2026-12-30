package wiki.ecohub.game.particle

import org.bukkit.NamespacedKey
import org.bukkit.Particle
import org.bukkit.Registry

/**
 * The particle with [key], such as `minecraft:flame`, or null if there is none.
 */
fun particleOrNull(key: String): Particle? =
    NamespacedKey.fromString(key.lowercase())?.let(Registry.PARTICLE_TYPE::get)

/**
 * The particle with [key], such as `minecraft:flame`.
 *
 * @throws IllegalArgumentException If there is no particle with [key].
 */
fun particleOf(key: String): Particle =
    requireNotNull(particleOrNull(key)) { "Unknown particle: $key" }
