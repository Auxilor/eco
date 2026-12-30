package wiki.ecohub.modules.particles.animation

import org.bukkit.util.Vector
import wiki.ecohub.config.Config
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.math.lerp
import kotlin.math.PI

private const val TICKS_PER_SECOND = 20

private fun turn(perSecond: Double, tick: Int): Double = perSecond * 2 * PI * tick / TICKS_PER_SECOND

/** A ring at a fixed `height`, `radius` wide, turning `spirals-per-second` times a second. */
internal class CircleParticleAnimation : ParticleAnimation("circle") {
    private var spiralsPerSecond = 0.0
    private var radius = 0.0
    private var height = 0.0

    override fun getOffset(tick: Int) = Vector(
        NumberUtils.fastSin(turn(spiralsPerSecond, tick)) * radius,
        height,
        NumberUtils.fastCos(turn(spiralsPerSecond, tick)) * radius
    )

    override fun reloadAnimation(config: Config) {
        spiralsPerSecond = config.getDouble("spirals-per-second")
        radius = config.getDouble("radius")
        height = config.getDouble("height")
    }
}

/** A ring `radius` wide turning `spirals-per-second` times a second, rising and falling by `height` `rises-per-second` times a second. */
internal open class SpiralParticleAnimation(id: String = "spiral") : ParticleAnimation(id) {
    private var spiralsPerSecond = 0.0
    private var risesPerSecond = 0.0
    private var radius = 0.0
    private var height = 0.0

    override fun getOffset(tick: Int) = Vector(
        NumberUtils.fastSin(turn(spiralsPerSecond, tick)) * radius,
        -NumberUtils.fastCos(turn(risesPerSecond, tick)) * height,
        NumberUtils.fastCos(turn(spiralsPerSecond, tick)) * radius
    )

    override fun reloadAnimation(config: Config) {
        spiralsPerSecond = config.getDouble("spirals-per-second")
        risesPerSecond = config.getDouble("rises-per-second")
        radius = config.getDouble("radius")
        height = config.getDouble("height")
    }
}

/**
 * A [SpiralParticleAnimation] mirrored through the center every other tick.
 */
internal class DoubleSpiralParticleAnimation : SpiralParticleAnimation("double_spiral") {
    override fun getOffset(tick: Int): Vector =
        super.getOffset(tick).apply { if (tick % 2 == 0) multiply(-1) }
}

/** Two crossing rings `radius` wide, turning `spirals-per-second` times a second, tilted by `x-offset` and `y-offset`. */
internal class TiltedRingsParticleAnimation : ParticleAnimation("tilted_rings") {
    private var spiralsPerSecond = 0.0
    private var radius = 0.0
    private var xOffset = 0.0
    private var yOffset = 0.0

    override fun getOffset(tick: Int): Vector {
        val sin = NumberUtils.fastSin(turn(spiralsPerSecond * 2, tick)) * radius
        val cos = NumberUtils.fastCos(turn(spiralsPerSecond * 2, tick)) * radius
        val ring = if (tick % 2 == 0) Vector(sin, 0.0, cos) else Vector(0.0, sin, cos)

        return ring.rotateAroundY(NumberUtils.fastCos(yOffset)).rotateAroundX(NumberUtils.fastCos(xOffset))
    }

    override fun reloadAnimation(config: Config) {
        spiralsPerSecond = config.getDouble("spirals-per-second")
        radius = config.getDouble("radius")
        xOffset = config.getDouble("x-offset")
        yOffset = config.getDouble("y-offset")
    }
}

/** Two opposite points circling from `small-radius` to `large-radius` and `start-height` to `end-height` over `ticks`, then starting again. */
internal class TwirlParticleAnimation : ParticleAnimation("twirl") {
    private var smallRadius = 0.0
    private var largeRadius = 0.0
    private var ticks = 0.0
    private var startHeight = 0.0
    private var endHeight = 0.0
    private var spiralsPerSecond = 0.0

    override fun getOffset(tick: Int): Vector {
        val progress = tick % ticks / ticks
        val radius = lerp(a = smallRadius, b = largeRadius, t = progress)
        val offset = Vector(
            NumberUtils.fastSin(turn(spiralsPerSecond, tick)) * radius,
            lerp(a = startHeight, b = endHeight, t = progress),
            NumberUtils.fastCos(turn(spiralsPerSecond, tick)) * radius
        )

        return if (tick % 2 == 0) offset.setX(-offset.x).setZ(-offset.z) else offset
    }

    override fun reloadAnimation(config: Config) {
        smallRadius = config.getDouble("small-radius")
        largeRadius = config.getDouble("large-radius")
        ticks = config.getDouble("ticks")
        startHeight = config.getDouble("start-height")
        endHeight = config.getDouble("end-height")
        spiralsPerSecond = config.getDouble("spirals-per-second")
    }
}
