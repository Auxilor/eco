package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.util.Vector
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the victim entity's velocity to the specified x, y, z components.
 *
 * Reads `x`, `y` and `z`.
 */
object EffectSetVictimVelocity : Effect<NoCompileData>("set_victim_velocity") {
    override val description = "Sets the victim entity's velocity to the specified x, y, z components."
    override val categories = setOf("movement", "combat")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "x",
            message = "You must specify the velocity x component!",
            description = "The X component of the velocity vector. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0"
        )
        require(
            name = "y",
            message = "You must specify the velocity y component!",
            description = "The Y component of the velocity vector. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1.5"
        )
        require(
            name = "z",
            message = "You must specify the velocity z component!",
            description = "The Z component of the velocity vector. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false

        plugin.scheduler.onEntity(victim).runLater(1) {
            victim.velocity = Vector(
                config.getDoubleFromExpression("x", data),
                config.getDoubleFromExpression("y", data),
                config.getDoubleFromExpression("z", data)
            )
        }

        return true
    }
}
