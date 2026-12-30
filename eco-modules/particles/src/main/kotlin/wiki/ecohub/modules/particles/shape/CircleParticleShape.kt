package wiki.ecohub.modules.particles.shape

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.cosSin
import wiki.ecohub.math.plusAssign
import kotlin.math.PI

/**
 * The `circle` shape: one particle per tick going round a circle above the anchor location.
 *
 * Reads `radius`, `duration`, `height`, `pitch` and `roll`; one full circle takes `duration` ticks, and the shape stops after that.
 */
object CircleParticleShape : ParticleShape<NoCompileData>("circle") {
    override val schema = CircleParticleShapeSpec::class

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius of the circle in blocks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1.5"
        )
        require(
            name = "duration",
            message = "You must specify the duration!",
            description = "How long in ticks the animation runs for, and the period of one full circle. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "40"
        )
        require(
            name = "height",
            message = "You must specify the height!",
            description = "The height above the anchor location to draw the circle at. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1"
        )
        require(
            name = "pitch",
            message = "You must specify the pitch!",
            description = "The pitch to rotate the circle by, in degrees. 0 draws a flat, horizontal circle. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0"
        )
        require(
            name = "roll",
            message = "You must specify the roll!",
            description = "The roll to rotate the circle by, in degrees. 0 draws a flat, horizontal circle. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0"
        )
    }

    /**
     * Implementation notes:
     * - `circleVector += Float3(x = 0f, y = height.toFloat(), z = 0f)`: Add height after to not break circle's center
     */
    override fun getParticleLocations(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float2,
        location: Float3,
        config: Config,
        player: Player,
        compileData: NoCompileData
    ): Collection<Float3> {
        val radius = config.getDoubleFromExpression("radius", player)
        val duration = config.getIntFromExpression("duration", player)
        val height = config.getDoubleFromExpression("height", player)

        val pitch = Math.toRadians(config.getDoubleFromExpression("pitch", player))
        val roll = Math.toRadians(config.getDoubleFromExpression("roll", player))

        val circleVector = Float3(
            x = (NumberUtils.fastSin(2 * PI * tick / duration) * radius).toFloat(),
            y = 0f,
            z = (NumberUtils.fastCos(2 * PI * tick / duration) * radius).toFloat()
        )

        rotate(
            vector = circleVector, yaw = 0f, pitch = pitch.toFloat(), roll = roll.toFloat()
        )

        circleVector += Float3(x = 0f, y = height.toFloat(), z = 0f)

        return setOf(location + circleVector)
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

    private fun rotate(vector: Float3, yaw: Float, pitch: Float, roll: Float): Float3 {
        val (cosYaw, sinYaw) = yaw.cosSin()
        val (cosPitch, sinPitch) = pitch.cosSin()
        val (cosRoll, sinRoll) = roll.cosSin()

        val x1 = vector.x * cosYaw + vector.z * sinYaw
        val z1 = -vector.x * sinYaw + vector.z * cosYaw

        val y2 = vector.y * cosPitch - z1 * sinPitch
        val z2 = vector.y * sinPitch + z1 * cosPitch

        val x3 = x1 * cosRoll - y2 * sinRoll
        val y3 = x1 * sinRoll + y2 * cosRoll

        return Float3(x = x3, y = y3, z = z2)
    }
}
