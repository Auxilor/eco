package wiki.ecohub.modules.particles.shape

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData

/**
 * The `projectile_trail` shape: a particle at the entity every `gap` ticks.
 *
 * Reads `gap`; stops once the entity is on the ground or dead.
 */
object ProjectileTrailParticleShape : ParticleShape<NoCompileData>("projectile_trail") {
    override val schema = ProjectileTrailParticleShapeSpec::class

    override val arguments = arguments {
        require(
            name = "gap",
            message = "You must specify the gap between particles!",
            description = "How many ticks to wait between each particle of the trail. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "2"
        )
    }

    override fun getParticleLocations(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float3,
        location: Float3,
        config: Config,
        player: Player,
        compileData: NoCompileData
    ): Collection<Float3> {
        if (tick == 0) {
            return emptySet()
        }

        val gap = config.getIntFromExpression("gap", player)

        if (tick % gap != 0) {
            return emptySet()
        }

        return setOf(entityLocation)
    }

    override fun shouldStopTicking(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float2,
        location: Float3,
        lastLocation: Float3,
        config: Config,
        player: Player,
        entity: Entity,
        compileData: NoCompileData
    ): Boolean = entity.isOnGround || entity.isDead
}
