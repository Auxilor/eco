package wiki.ecohub.modules.effectssystem.internal.mutator.context

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the victim to the closest living entity to the location.
 *
 * Registered as the `victim_to_nearest_entity` mutator. Reads `radius` and `include_player`.
 */
object MutatorVictimToNearestEntity : Mutator<NoCompileData>("victim_to_nearest_entity") {
    override val description = "Sets the victim to the closest living entity to the location."

    override val categories = setOf("victim", "entity")

    override val additionalInfo = listOf("No-ops if there are no living entities in range.")

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius to search in!",
            description = "The radius around the location to search for entities in.",
            type = ArgType.EXPRESSION,
            example = "8"
        )
        optional(
            "include_player",
            description = "If the trigger's player can be selected as the new victim.",
            type = ArgType.BOOLEAN,
            default = "false",
            example = "false"
        )
    }

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.LOCATION becomes TriggerParameter.VICTIM
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location ?: return data
        val world = location.world ?: return data

        val radius = config.getDoubleFromExpression("radius", data)
        val includePlayer = config.has("include_player") && config.getBool("include_player")

        if (!location.isReachable(radius)) {
            return data
        }

        val nearest = world.getNearbyEntities(location, radius, radius, radius)
            .filterIsInstance<LivingEntity>()
            .filter { includePlayer || it != data.player }
            .minByOrNull { it.location.distanceSquared(location) }
            ?: return data

        return data.copy(victim = nearest)
    }
}
