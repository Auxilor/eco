package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Multiplies the total damage of the triggering damage event by a given amount.
 *
 * Reads `multiplier`.
 */
object EffectTotalDamageMultiplier : Effect<NoCompileData>("total_damage_multiplier") {
    override val description = "Multiplies the total damage of the triggering damage event by a given amount."
    override val categories = setOf("combat")

    override val supportsDelay = false

    override val parameters = setOf(
        TriggerParameter.EVENT
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the damage multiplier!",
            description = "The value to multiply the event's damage by. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.05"
        )
    }

    override val runOrder = RunOrder.END

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val event = data.event as? EntityDamageEvent ?: return false
        event.damage *= config.getDoubleFromExpression("multiplier", data)

        return true
    }
}
