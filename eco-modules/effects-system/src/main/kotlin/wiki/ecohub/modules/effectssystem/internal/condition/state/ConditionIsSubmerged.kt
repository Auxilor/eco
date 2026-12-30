package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.Location
import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the entity is fully submerged in a liquid.
 *
 * Registered as the `is_submerged` condition.
 */
object ConditionIsSubmerged: Condition<NoCompileData>("is_submerged") {
    override val description = "Passes when the entity is fully submerged in a liquid."
    override val categories = setOf("player")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val livingEntity = dispatcher.get<LivingEntity>() ?: return false

        val box = livingEntity.boundingBox
        val max = box.max.let { Location(livingEntity.world, it.x, it.y, it.z) }
        val min = box.min.let { Location(livingEntity.world, it.x, it.y, it.z) }
        val center = box.center.let { Location(livingEntity.world, it.x, it.y, it.z) }

        val areLocationsBothLiquid = listOf(livingEntity.location, livingEntity.eyeLocation, max, min, center).all { location ->
            val locationMaterial = location.block.type
            locationMaterial == materialOf("minecraft:water") || locationMaterial == materialOf("minecraft:lava")
        }
        return areLocationsBothLiquid
    }

}
