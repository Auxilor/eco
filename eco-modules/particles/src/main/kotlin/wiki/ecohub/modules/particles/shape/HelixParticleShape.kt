package wiki.ecohub.modules.particles.shape

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.math.NumberUtils
import kotlin.math.PI

/**
 * The `helix` shape: one particle per tick climbing a helix around the anchor location.
 *
 * Reads `height`, `duration`, `speed` and `radius`; stops after `duration` ticks.
 */
object HelixParticleShape : ParticleShape<NoCompileData>("helix") {
    override val schema = HelixParticleShapeSpec::class

    override val arguments = arguments {
        require(
            name = "height",
            message = "You must specify the height!",
            description = "The total height the helix climbs over one duration. Supports expressions.",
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
            name = "speed",
            message = "You must specify the speed!",
            description = "How quickly the helix rotates as it climbs. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1"
        )
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius of the helix in blocks. Supports expressions.",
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
        val height = config.getDoubleFromExpression("height", player)
        val duration = config.getIntFromExpression("duration", player)
        val speed = config.getDoubleFromExpression("speed", player)
        val radius = config.getDoubleFromExpression("radius", player)

        val x = NumberUtils.fastCos(tick / (2 * PI) * speed) * radius
        val y = height * (tick % duration) / duration
        val z = NumberUtils.fastSin(tick / (2 * PI) * speed) * radius

        return setOf(location + Float3(x = x.toFloat(), y = y.toFloat(), z = z.toFloat()))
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
