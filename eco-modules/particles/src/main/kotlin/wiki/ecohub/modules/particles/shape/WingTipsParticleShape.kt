package wiki.ecohub.modules.particles.shape

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.math.rotateAroundY

/**
 * The `wing_tips` shape: two particles either side of the entity, 1.2 blocks out along its facing direction turned 90 degrees.
 *
 * Takes no arguments and draws once.
 */
object WingTipsParticleShape : ParticleShape<NoCompileData>("wing_tips") {
    override val schema = WingTipsParticleShapeSpec::class

    private val angle90 by lazy { Math.toRadians(90.0).toFloat() }
    private val angleNeg90 by lazy { Math.toRadians(-90.0).toFloat() }

    override fun getParticleLocations(
        tick: Int,
        entityLocation: Float3,
        entityDirection: Float3,
        location: Float3,
        config: Config,
        player: Player,
        compileData: NoCompileData
    ): Collection<Float3> {
        val point1 = entityLocation + (entityDirection * 1.2f).rotateAroundY(angle90)
        val point2 = entityLocation + (entityDirection * 1.2f).rotateAroundY(angleNeg90)

        return setOf(
            point1,
            point2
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
    ): Boolean = true
}
