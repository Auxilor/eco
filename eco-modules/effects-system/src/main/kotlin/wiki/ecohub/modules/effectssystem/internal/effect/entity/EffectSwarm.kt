package wiki.ecohub.modules.effectssystem.internal.effect.entity

import org.bukkit.entity.Monster
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Causes all nearby monsters within a radius to target the victim.
 *
 * Reads `radius` and `entities`.
 */
object EffectSwarm : Effect<List<TestableEntity>?>("swarm") {
    override val description = "Causes all nearby monsters within a radius to target the victim."
    override val categories = setOf("combat", "entity")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the maximum distance to swarm the victim from!",
            description = "The radius to search for monsters that will target the victim. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: List<TestableEntity>?): Boolean {
        val victim = data.victim ?: return false

        val radius = config.getDoubleFromExpression("radius", data)

        if (!victim.location.isReachable(radius)) {
            return false
        }

        victim.getNearbyEntities(radius, radius, radius)
            .filterIsInstance<Monster>()
            .filter { compileData?.any { t -> t.matches(it) } != false }
            .forEach { it.target = victim }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): List<TestableEntity>? {
        return config.getStringsOrNull("entities")
            ?.mapNotNull { Entities.lookup(it) }
    }
}
