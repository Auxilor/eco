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
 * A straight beam from the location along the direction.
 *
 * Reads `radius`, `distance`, `pierce_blocks` and `pierce_entities`. Stops at the first entity unless
 * `pierce_entities` is true, and at the first solid block unless `pierce_blocks` is true.
 */
object AOEShapeBeam : AOEShape<NoCompileData>("beam") {
    override val arguments = arguments {
        require(name = "radius", message = "You must specify the beam radius!")
        require(name = "distance", message = "You must specify the distance!")
        require(name = "pierce_blocks", message = "You must specify whether the beam pierces blocks!")
        require(name = "pierce_entities", message = "You must specify whether the beam pierces entities!")
    }

    override fun getEntities(
        location: Float3,
        direction: Float3,
        world: World,
        config: Config,
        data: TriggerData,
        compileData: NoCompileData
    ): Collection<LivingEntity> {
        val distance = config.getIntFromExpression("distance", data)
        val radius = config.getDoubleFromExpression("radius", data)

        val piercesBlocks = config.getBool("pierce_blocks")
        val piercesEntities = config.getBool("pierce_entities")

        val offset = direction.normalize()

        val entities = mutableSetOf<LivingEntity>()

        for (i in 1..distance) {
            val center = (location + offset * i.toFloat()).toLocation(world)

            if (!center.isReachable(radius)) {
                return entities
            }

            val atBeamPoint = world.getNearbyEntities(center, radius, radius, radius)
                .filterIsInstance<LivingEntity>()
                .filterNot { it.uniqueId == data.player?.uniqueId }

            entities += atBeamPoint

            if (!piercesEntities && entities.isNotEmpty()) {
                return entities
            }

            if (!piercesBlocks && !center.block.isEmpty) {
                return entities
            }

            location += offset
        }

        return entities
    }

    override fun getBlocks(
        location: Float3,
        direction: Float3,
        world: World,
        config: Config,
        data: TriggerData,
        compileData: NoCompileData
    ): Collection<Block> {
        val distance = config.getIntFromExpression("distance", data)
        val radius = config.getDoubleFromExpression("radius", data)

        val piercesBlocks = config.getBool("pierce_blocks")
        val piercesEntities = config.getBool("pierce_entities")

        val offset = direction.normalize()

        val blocks = mutableSetOf<Block>()

        for (i in 0..distance) {
            val center = (location + offset * i.toFloat()).toLocation(world)

            if (!center.isReachable(radius)) {
                return blocks
            }

            val atBeamPoint = center.getNearbyBlocksInSphere(radius)

            blocks += atBeamPoint

            val entitiesAtPoint = world.getNearbyEntities(center, radius, radius, radius)
                .filterIsInstance<LivingEntity>()
                .filterNot { it.uniqueId == data.player?.uniqueId }

            if (!piercesEntities && entitiesAtPoint.isNotEmpty()) {
                return blocks
            }

            if (!piercesBlocks && !center.block.isEmpty) {
                return blocks
            }

            location += offset
        }

        return blocks
    }
}
