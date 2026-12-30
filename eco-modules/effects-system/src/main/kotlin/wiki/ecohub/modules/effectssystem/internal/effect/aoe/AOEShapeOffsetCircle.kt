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
import wiki.ecohub.math.normalize
import wiki.ecohub.math.toLocation
import wiki.ecohub.rules.trigger.TriggerData

/**
 * A sphere centred a distance in front of the location.
 *
 * Reads `radius` and `offset`.
 */
object AOEShapeOffsetCircle : AOEShape<NoCompileData>("offset_circle") {
    override val arguments = arguments {
        require(name = "radius", message = "You must specify the circle radius!")
        require(name = "offset", message = "You must specify the circle offset!")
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
        val offset = config.getDoubleFromExpression("offset", data)

        val center = (location + direction.normalize() * offset.toFloat()).toLocation(world)

        if (!center.isReachable(radius)) {
            return emptyList()
        }

        return world.getNearbyEntities(center, radius, radius, radius).filterIsInstance<LivingEntity>()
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
        val offset = config.getDoubleFromExpression("offset", data)

        val center = (location + direction.normalize() * offset.toFloat()).toLocation(world)

        if (!center.isReachable(radius)) {
            return emptyList()
        }

        return center.getNearbyBlocksInSphere(radius)
    }
}
