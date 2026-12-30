package wiki.ecohub.game.particle

import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import wiki.ecohub.game.entity.player.spawnParticleWithOffset
import wiki.ecohub.game.world.spawnParticleWithOffset

/**
 * A particle backed directly by a bukkit [Particle], with no extra data.
 *
 * @param particle The particle.
 */
class SimpleParticle(
    /**
     * The particle to be spawned.
     */
    private val particle: Particle
) : SpawnableParticle {
    /**
     * Spawn the particle at a location.
     *
     * Particles that require data which a bare particle name cannot carry are not spawned,
     * as spawning them without that data would throw.
     *
     * Implementation notes:
     * - `}`: Any other data type requires data that a bare particle name cannot carry, e.g. DUST
     *   needs a colour. Spawning it without data throws, so it is skipped here - use a
     *   particle factory instead, e.g. dust:00ff00 or dust_transition:ff0000:00ff00.
     *
     *   @param location The location.
     *   @param amount   The amount to spawn.
     */
    override fun spawn(
        location: Location,
        amount: Int
    ) {
        val world = location.world ?: return

        val dataType = particle.dataType

        if (dataType == Void::class.java) {
            world.spawnParticleWithOffset(particle, location, amount, Vector(), 0.0)
        } else if (dataType == Float::class.javaObjectType) {
            world.spawnParticleWithOffset(particle, location, amount, Vector(), 0.0, 0f)
        } else if (dataType == Int::class.javaObjectType) {
            world.spawnParticleWithOffset(particle, location, amount, Vector(), 0.0, 0)
        }
    }

    /**
     * Spawn the particle at a location, visible only to a single player.
     *
     * Skips the same data-carrying particles as [spawn].
     *
     * @param player   The player to spawn the particle for.
     * @param location The location.
     * @param amount   The amount to spawn.
     */
    override fun spawnTo(
        player: Player,
        location: Location,
        amount: Int
    ) {
        val dataType = particle.dataType

        if (dataType == Void::class.java) {
            player.spawnParticleWithOffset(particle, location, amount, Vector(), 0.0)
        } else if (dataType == Float::class.javaObjectType) {
            player.spawnParticleWithOffset(particle, location, amount, Vector(), 0.0, 0f)
        } else if (dataType == Int::class.javaObjectType) {
            player.spawnParticleWithOffset(particle, location, amount, Vector(), 0.0, 0)
        }
    }
}
