package wiki.ecohub.modules.effectssystem.internal.effect.aoe

import dev.romainguy.kotlin.math.Float3
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.getNearbyBlocksInSphere
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.math.normalize
import wiki.ecohub.math.plusAssign
import wiki.ecohub.math.toLocation
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Steps forward from the location and returns whatever is found at the first point that has any.
 *
 * Reads `max_distance` and `radius`.
 */
object AOEShapeScanInFront : AOEShape<NoCompileData>("scan_in_front") {
    override val arguments = arguments {
        require(name = "radius", message = "You must specify the scan radius!")
        require(name = "max_distance", message = "You must specify the maximum distance!")
    }

    override fun getEntities(
        location: Float3,
        direction: Float3,
        world: World,
        config: Config,
        data: TriggerData,
        compileData: NoCompileData
    ): Collection<LivingEntity> {
        val maxDistance = config.getIntFromExpression("max_distance", data)
        val radius = config.getDoubleFromExpression("radius", data)

        val offset = direction.normalize()

        for (i in 1..maxDistance) {
            val center = (location + offset * i.toFloat()).toLocation(world)

            if (!center.isReachable(radius)) {
                return emptyList()
            }

            val entities = world
                .getNearbyEntities(center, radius, radius, radius)
                .filterIsInstance<LivingEntity>()
                .filterNot { it.uniqueId == data.player?.uniqueId }

            if (entities.isNotEmpty()) {
                return entities
            }

            location += offset
        }

        return emptyList()
    }

    override fun getBlocks(
        location: Float3,
        direction: Float3,
        world: World,
        config: Config,
        data: TriggerData,
        compileData: NoCompileData
    ): Collection<Block> {
        val maxDistance = config.getIntFromExpression("max_distance", data)
        val radius = config.getDoubleFromExpression("radius", data)

        val offset = direction.normalize()

        for (i in 0..maxDistance) {
            val center = (location + offset * i.toFloat()).toLocation(world)

            if (!center.isReachable(radius)) {
                return emptyList()
            }

            val blocks = center
                .getNearbyBlocksInSphere(radius)
                .filterNot { it.isEmpty }

            if (blocks.isNotEmpty()) {
                return blocks
            }

            location += offset
        }

        return emptyList()
    }
}
