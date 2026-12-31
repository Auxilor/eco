package wiki.ecohub.game.particle

import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import wiki.ecohub.game.entity.player.spawnParticleWithOffset
import wiki.ecohub.game.lookup.LookupArg
import wiki.ecohub.game.world.spawnParticleWithOffset
import wiki.ecohub.ui.text.toParticleColor
import wiki.ecohub.ui.text.toParticleSize

private const val MIN_PARTS = 2
private const val MAX_PARTS = 3

/**
 * Creates dust particles that fade between two colours, e.g. `dust_transition:ff0000:0000ff`.
 */
@LookupArg(
    usage = "dust_transition:<from>:<to>:[size]",
    description = "Dust that fades from one color to another. `transition` also works in place of `dust_transition`. The size is `1` if not set.",
    example = "dust_transition:ff0000:0000ff"
)
object ParticleFactoryDustTransition : ParticleFactory {
    /**
     * Get the names this factory is registered under.
     *
     * @return The names.
     */
    override fun getNames() = listOf(
        "dust_transition",
        "transition"
    )

    /**
     * Create a transitioning dust particle from a key formatted as `<from>:<to>` or
     * `<from>:<to>:<size>`.
     *
     * @param key The key.
     * @return The particle, or null if the key is invalid.
     */
    override fun create(key: String): SpawnableParticle? {
        val parts = key.split(":")

        if (parts.size !in MIN_PARTS..MAX_PARTS) {
            return null
        }

        val from = parts[0].toParticleColor() ?: return null
        val to = parts[1].toParticleColor() ?: return null
        val size = parts.getOrNull(2).toParticleSize() ?: return null

        return SpawnableParticleDustTransition(Particle.DustTransition(from, to, size))
    }

    /**
     * A dust particle that fades between two fixed colours.
     */
    private class SpawnableParticleDustTransition(
        private val options: Particle.DustTransition
    ) : SpawnableParticle {
        /**
         * Spawn the particle at a location.
         *
         * @param location The location.
         * @param amount The amount to spawn.
         */
        override fun spawn(location: Location, amount: Int) {
            val world = location.world ?: return

            world.spawnParticleWithOffset(particleOf("minecraft:dust_color_transition"), location, amount, Vector(), 0.0, options)
        }

        /**
         * Spawn the particle at a location, visible only to a single player.
         *
         * @param player The player to spawn the particle for.
         * @param location The location.
         * @param amount The amount to spawn.
         */
        override fun spawnTo(player: Player, location: Location, amount: Int) {
            player.spawnParticleWithOffset(particleOf("minecraft:dust_color_transition"), location, amount, Vector(), 0.0, options)
        }
    }
}
