package wiki.ecohub.game.particle

import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import wiki.ecohub.game.entity.player.spawnParticleWithOffset
import wiki.ecohub.game.lookup.LookupArg
import wiki.ecohub.game.world.spawnParticleWithOffset
import wiki.ecohub.ui.text.toParticleColor

/**
 * Creates coloured entity effect particles, the swirls used by potion effects,
 * e.g. `entity_effect:15fe2f`.
 */
@LookupArg(
    usage = "entity_effect:<color>",
    description = "The swirls used by potion effects.",
    example = "entity_effect:15fe2f"
)
object ParticleFactoryEntityEffect : ParticleFactory {
    /**
     * Get the names this factory is registered under.
     *
     * @return The names.
     */
    override fun getNames() = listOf(
        "entity_effect"
    )

    /**
     * Create an entity effect particle from a key formatted as `<color>`.
     *
     * @param key The key.
     * @return The particle, or null if the key is invalid.
     */
    override fun create(key: String): SpawnableParticle? {
        val color = key.toParticleColor() ?: return null

        return SpawnableParticleEntityEffect(color)
    }

    /**
     * An entity effect particle with a fixed colour.
     */
    private class SpawnableParticleEntityEffect(
        private val color: Color
    ) : SpawnableParticle {
        /**
         * Spawn the particle at a location.
         *
         * @param location The location.
         * @param amount The amount to spawn.
         */
        override fun spawn(location: Location, amount: Int) {
            val world = location.world ?: return

            world.spawnParticleWithOffset(particleOf("minecraft:entity_effect"), location, amount, Vector(), 0.0, color)
        }

        /**
         * Spawn the particle at a location, visible only to a single player.
         *
         * @param player The player to spawn the particle for.
         * @param location The location.
         * @param amount The amount to spawn.
         */
        override fun spawnTo(player: Player, location: Location, amount: Int) {
            player.spawnParticleWithOffset(particleOf("minecraft:entity_effect"), location, amount, Vector(), 0.0, color)
        }
    }
}
