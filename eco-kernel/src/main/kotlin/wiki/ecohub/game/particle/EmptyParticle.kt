package wiki.ecohub.game.particle

import org.bukkit.Location

/**
 * Empty (invalid) particle that is spawned when an invalid key is provided.
 */
class EmptyParticle : SpawnableParticle {
    override fun spawn(
        location: Location,
        amount: Int
    ) = Unit
}
