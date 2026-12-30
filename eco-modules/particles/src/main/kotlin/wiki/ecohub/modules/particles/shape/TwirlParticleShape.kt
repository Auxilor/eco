package wiki.ecohub.modules.particles.shape

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.lerp
import kotlin.math.PI

/**
 * The `twirl` shape: one particle per tick spinning round the anchor location while its radius and height change.
 *
 * Reads `small-radius`, `large-radius`, `duration`, `start-height`, `end-height` and `speed`; alternate ticks are mirrored, and the shape stops after `duration` ticks.
 */
object TwirlParticleShape : ParticleShape<NoCompileData>("twirl") {
    override val schema = TwirlParticleShapeSpec::class

    override val arguments = arguments {
        require(
            name = "small-radius",
            message = "You must specify the small radius!",
            description = "The radius the twirl starts at, in blocks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0.5"
        )
        require(
            name = "large-radius",
            message = "You must specify the large radius!",
            description = "The radius the twirl ends at, in blocks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "2"
        )
        require(
            name = "duration",
            message = "You must specify the duration!",
            description = "How long in ticks the animation runs for. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "40"
        )
        require(
            name = "start-height",
            message = "You must specify the start height!",
            description = "The height above the anchor location the twirl starts at. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0"
        )
        require(
            name = "end-height",
            message = "You must specify the end height!",
            description = "The height above the anchor location the twirl ends at. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "2"
        )
        require(
            name = "speed",
            message = "You must specify the speed!",
            description = "How quickly the twirl rotates as it grows. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1"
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
        val small = config.getDoubleFromExpression("small-radius", player)
        val large = config.getDoubleFromExpression("large-radius", player)
        val duration = config.getDoubleFromExpression("duration", player)
        val radius = lerp(a = small, b = large, t = tick / duration)
        val startHeight = config.getDoubleFromExpression("start-height", player)
        val endHeight = config.getDoubleFromExpression("end-height", player)
        val height = lerp(a = startHeight, b = endHeight, t = tick / duration)
        val speed = config.getDoubleFromExpression("speed", player)

        return setOf(
            Float3(
                x = (NumberUtils.fastSin(2 * PI * tick / duration * speed) * radius).toFloat(),
                y = height.toFloat(),
                z = (NumberUtils.fastCos(2 * PI * tick / duration * speed) * radius).toFloat()
            ).apply {
                if (tick % 2 == 0) {
                    x = -x
                    z = -z
                }
            } + location
        )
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
    ): Boolean = tick >= config.getIntFromExpression("duration", player)
}
