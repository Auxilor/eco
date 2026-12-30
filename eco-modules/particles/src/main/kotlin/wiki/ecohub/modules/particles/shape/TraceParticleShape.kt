package wiki.ecohub.modules.particles.shape

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.math.distance

private const val MAX_TICKS = 100
private const val ARRIVED_DISTANCE = 0.25

/**
 * The `trace` shape: one particle per tick moving along a line from the location to the entity.
 *
 * Reads `spacing`; stops once a particle reaches the entity, or after 100 ticks.
 */
object TraceParticleShape : ParticleShape<NoCompileData>("trace") {
    override val schema = TraceParticleShapeSpec::class

    override val arguments = arguments {
        require(
            name = "spacing",
            message = "You must specify the spacing!",
            description = "The distance between each particle along the traced line. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0.5"
        )
    }

    override fun getParticleLocations(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float2,
        location: Float3,
        config: Config,
        player: Player,
        compileData: NoCompileData
    ): Collection<Float3> {
        val length = location.distance(entityLocation)

        if (length == 0f) {
            return setOf(location)
        }

        val travelled = tick * config.getDoubleFromExpression("spacing", player).toFloat()

        return setOf(location + (entityLocation - location) * (travelled / length).coerceAtMost(1f))
    }

    override fun shouldStopTicking(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float2,
        location: Float3,
        lastLocation: Float3,
        config: Config,
        player: Player,
        compileData: NoCompileData
    ): Boolean = entityLocation.distance(lastLocation) < ARRIVED_DISTANCE || tick > MAX_TICKS
}
