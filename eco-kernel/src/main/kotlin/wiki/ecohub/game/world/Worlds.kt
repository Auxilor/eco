package wiki.ecohub.game.world

import org.bukkit.Bukkit
import org.bukkit.FluidCollisionMode
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.Particle
import org.bukkit.Registry
import org.bukkit.SoundCategory
import org.bukkit.World
import org.bukkit.entity.Entity
import org.bukkit.util.Vector
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin as eco

/**
 * Spawn an entity of [type], such as `minecraft:zombie`, running [configure] on it before it
 * appears.
 */
fun World.spawnEntityByKey(
    type: String,
    location: Location,
    configure: ((Entity) -> Unit)? = null
): Entity = spawn(location, entityClassOf(type)) { entity ->
    configure?.invoke(entity)
}

/**
 * Play [sound], such as `minecraft:entity.player.levelup`, to every player nearby, in [category],
 * such as `BLOCKS`.
 */
fun World.playSoundInCategory(location: Location, sound: String, category: String, volume: Float, pitch: Float) {
    playSound(location, sound, soundCategoryOf(category), volume, pitch)
}

/**
 * Show [particle] to every player nearby. [data] is the particle's
 * extra options, such as a dust colour, or null if it takes none.
 */
fun World.spawnParticleWithOffset(
    particle: Particle,
    location: Location,
    count: Int,
    offset: Vector,
    speed: Double,
    data: Any? = null
) {
    spawnParticle(particle, location, count, offset.x, offset.y, offset.z, speed, data)
}

/**
 * The entity class of the entity type with key [type].
 *
 * @throws IllegalArgumentException When the type is unknown or cannot be spawned.
 */
internal fun entityClassOf(type: String): Class<out Entity> {
    val entityType = NamespacedKey.fromString(type)?.let(Registry.ENTITY_TYPE::get)
        ?: throw IllegalArgumentException("Unknown entity type: $type")
    return entityType.entityClass ?: throw IllegalArgumentException("Entity type cannot be spawned: $type")
}

/** The sound category named [category], in any case. */
internal fun soundCategoryOf(category: String): SoundCategory = SoundCategory.valueOf(category.uppercase())

/**
 * Get the fluid collision mode for a ray trace.
 *
 * @param includeFluids If fluids should block the ray.
 * @return `ALWAYS` if fluids are included, otherwise `NEVER`.
 */
fun fluidCollisionModeOf(includeFluids: Boolean): FluidCollisionMode = if (includeFluids) {
    FluidCollisionMode.ALWAYS
} else {
    FluidCollisionMode.NEVER
}

/**
 * If the region holding the chunk at [chunkX], [chunkZ] can be touched from here. Always `true`
 * off Folia.
 */
fun World.isChunkReachable(chunkX: Int, chunkZ: Int): Boolean =
    !Platform.current.isFolia || Bukkit.getServer().isOwnedByCurrentRegion(this, chunkX, chunkZ)

/**
 * Run [block] on the region owning the chunk at [chunkX], [chunkZ], as a task of [plugin].
 * Always inline off Folia.
 */
inline fun World.runOwnedAt(chunkX: Int, chunkZ: Int, plugin: EcoPlugin = eco, crossinline block: () -> Unit) {
    if (isChunkReachable(chunkX, chunkZ)) {
        block()
    } else {
        plugin.scheduler.atChunk(this, chunkX, chunkZ).run { block() }
    }
}
