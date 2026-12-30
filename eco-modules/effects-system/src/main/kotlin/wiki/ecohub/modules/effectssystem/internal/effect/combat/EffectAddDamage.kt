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
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Adds extra damage to the triggering attack.
 *
 * Reads `damage`.
 */
object EffectAddDamage : Effect<NoCompileData>("add_damage") {
    override val description = "Adds extra damage to the triggering attack."
    override val categories = setOf("combat")
    override val additionalInfo = listOf("Requires a trigger that provides EVENT (e.g. take_damage, on_attack).")

    override val parameters = setOf(
        TriggerParameter.EVENT
    )

    override val arguments = arguments {
        require(
            name = "damage",
            message = "You must specify the damage to add!",
            description = "The amount of extra damage to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%victim_max_health% * 0.1"
        )
    }

    override val supportsDelay = false

    override val runOrder = RunOrder.LATE

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val damage = config.getDoubleFromExpression("damage", data)

        val event = data.event

        if (DisabledIntegrations.isEnabled("MythicMobs") && event is MythicDamageEvent) {
            event.damage += damage
            return true
        }

        if (event is EntityDamageEvent) {
            event.damage += damage
            return true
        }

        return true
    }
}
