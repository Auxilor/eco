package wiki.ecohub.modules.effectssystem.internal.effect.entity

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedStrings
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes all nearby entities within a radius. Players are never removed.
 *
 * Reads `radius`, `entities` and `remove_named`.
 */
object EffectRemoveNearbyEntities : Effect<NoCompileData>("remove_nearby_entities") {
    override val description = "Removes all nearby entities within a radius. Players are never removed."
    override val categories = setOf("entity", "world")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius to remove entities within. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        optional(
            "entities",
            description = "If specified, only these entity types will be removed. Supports placeholders.",
            type = ArgType.ENTITY_LIST
        )
        optional(
            "remove_named",
            description = "Whether entities with a custom name are removed too.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false

        val radius = config.getDoubleFromExpression("radius", data)
        val removeNamed = config.getBool("remove_named")

        val entities = config.getFormattedStrings("entities", data).map { Entities.lookup(it) }

        if (!location.isReachable(radius)) {
            return false
        }

        val toRemove = world.getNearbyEntities(location, radius, radius, radius).filter { entity ->
            entity !is Player &&
                (removeNamed || entity.customName == null) &&
                (entities.isEmpty() || entities.any { it.matches(entity) })
        }

        toRemove.forEach { it.remove() }

        return toRemove.isNotEmpty()
    }
}
