package wiki.ecohub.modules.particles.shape

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The `ground_spiral` shape: two particles per tick spiralling outwards from the entity along the ground.
 *
 * Reads `scalar`, `distance-scalar` and `duration`; stops after `duration` ticks.
 */
object GroundSpiralParticleShape : ParticleShape<NoCompileData>("ground_spiral") {
    override val schema = GroundSpiralParticleShapeSpec::class

    override val arguments = arguments {
        require(
            name = "scalar",
            message = "You must specify the scalar!",
            description = "How quickly the spiral rotates around the entity. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1"
        )
        require(
            name = "distance-scalar",
            message = "You must specify the distance scalar!",
            description = "How quickly the spiral expands outwards from the entity. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0.5"
        )
        require(
            name = "duration",
            message = "You must specify the duration!",
            description = "How long in ticks the animation runs for. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "40"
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
        val dx = cos(tick.toDouble() * 2 * PI / 20 * config.getDoubleFromExpression("scalar", player))
        val dz = sin(tick.toDouble() * 2 * PI / 20 * config.getDoubleFromExpression("scalar", player))

        return listOf(-1, 1).map { side ->
            entityLocation + Float3(
                x = dx.toFloat() * side * 3 * tick / 20 * config.getDoubleFromExpression("distance-scalar", player).toFloat(),
                y = 0.0f,
                z = dz.toFloat() * side * 3 * tick / 20 * config.getDoubleFromExpression("distance-scalar", player).toFloat()
            )
        }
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
    ): Boolean = tick > config.getIntFromExpression("duration", player)
}
