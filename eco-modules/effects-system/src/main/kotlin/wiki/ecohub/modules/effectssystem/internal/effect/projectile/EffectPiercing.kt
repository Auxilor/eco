package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import org.bukkit.entity.AbstractArrow
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Adds extra piercing levels to an arrow projectile, allowing it to pass through additional entities.
 *
 * Reads `level`.
 */
object EffectPiercing : Effect<NoCompileData>("piercing") {
    override val description = "Adds extra piercing levels to an arrow projectile, allowing it to pass through additional entities."
    override val categories = setOf("combat")

    override val arguments = arguments {
        require(
            name = "level",
            message = "You must specify the pierce level!",
            description = "The number of extra piercing levels to add to the arrow. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% / 20"
        )
    }

    override val parameters = setOf(
        TriggerParameter.PROJECTILE
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val arrow = data.projectile as? AbstractArrow ?: return false

        arrow.pierceLevel += config.getIntFromExpression("level", data)

        return true
    }
}
