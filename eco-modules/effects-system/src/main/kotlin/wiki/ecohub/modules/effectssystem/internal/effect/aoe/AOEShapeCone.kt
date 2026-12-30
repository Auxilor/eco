package wiki.ecohub.modules.effectssystem.internal.effect.aoe

import dev.romainguy.kotlin.math.Float3
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.getNearbyBlocksInSphere
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.game.world.toFloat3
import wiki.ecohub.math.angle
import wiki.ecohub.math.toLocation
import wiki.ecohub.math.xz
import wiki.ecohub.rules.trigger.TriggerData
import kotlin.math.abs

private const val BLOCK_CENTRE = 0.5

/**
 * A cone in front of the location, flat on the horizontal plane.
 *
 * Reads `radius` and `angle`, the maximum angle in degrees from the direction.
 */
object AOEShapeCone: AOEShape<NoCompileData>("cone") {
    override val arguments = arguments {
        require(name = "radius", message = "You must specify the cone radius!")
        require(name = "angle", message = "You must specify the angle of the cone!")
    }

    override fun getEntities(
        location: Float3,
        direction: Float3,
        world: World,
        config: Config,
        data: TriggerData,
        compileData: NoCompileData
    ): Collection<LivingEntity> {
        val radius = config.getDoubleFromExpression("radius", data)
        val maxAngle = config.getDoubleFromExpression("angle", data)

        val position = location.xz

        val direction2 = direction.xz

        val center = location.toLocation(world)

        if (!center.isReachable(radius)) {
            return emptyList()
        }

        return world.getNearbyEntities(center, radius, radius, radius)
            .filterIsInstance<LivingEntity>()
            .filter { element ->
                val entityPosition = element.location.toFloat3().xz

                val toEntityVector = entityPosition - position

                abs(direction2.angle(toEntityVector)) <= maxAngle / 2
            }
    }

    override fun getBlocks(
        location: Float3,
        direction: Float3,
        world: World,
        config: Config,
        data: TriggerData,
        compileData: NoCompileData
    ): Collection<Block> {
        val radius = config.getDoubleFromExpression("radius", data)
        val maxAngle = config.getDoubleFromExpression("angle", data)

        val position = location.xz

        val direction2 = direction.xz

        val center = location.toLocation(world)

        if (!center.isReachable(radius)) {
            return emptyList()
        }

        return center.getNearbyBlocksInSphere(radius)
            .filter { element ->
                val blockPosition = element.location.add(BLOCK_CENTRE, BLOCK_CENTRE, BLOCK_CENTRE).toFloat3().xz

                val toBlockVector = blockPosition - position

                abs(direction2.angle(toBlockVector)) <= maxAngle / 2
            }
    }
}
