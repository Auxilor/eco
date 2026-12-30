package wiki.ecohub.modules.effectssystem.internal.effect.combat

import io.lumine.mythic.bukkit.events.MythicDamageEvent
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.provider.DisabledIntegrations
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Multiplies the damage of the triggering attack.
 *
 * Reads `multiplier`.
 */
object EffectDamageMultiplier : Effect<NoCompileData>("damage_multiplier") {
    override val description = "Multiplies the damage of the triggering attack."
    override val categories = setOf("combat")
    override val additionalInfo = listOf("Requires a damage trigger (e.g. melee_attack, take_damage).")

    override val supportsDelay = false

    override val parameters = setOf(
        TriggerParameter.EVENT
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the damage multiplier!",
            description = "The damage multiplier to apply. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1.2 + %level% * 0.02"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val multiplier = config.getDoubleFromExpression("multiplier", data)

        val event = data.event

        if (DisabledIntegrations.isEnabled("MythicMobs") && event is MythicDamageEvent) {
            event.damage *= multiplier
            return true
        }

        if (event is EntityDamageEvent) {
            event.damage *= multiplier
            return true
        }

        return false
    }
}
