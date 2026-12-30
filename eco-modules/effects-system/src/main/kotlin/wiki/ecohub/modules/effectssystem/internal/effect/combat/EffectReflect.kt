package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.entity.LivingEntity
import org.bukkit.event.entity.EntityDamageByEntityEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.dealDamage
import wiki.ecohub.game.entity.withDamageType
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Reflects a portion of incoming damage back at the attacker.
 *
 * Reads `multiplier`, `true_damage` and `use_source`.
 */
object EffectReflect : Effect<NoCompileData>("reflect") {
    override val description = "Reflects a portion of incoming damage back at the attacker."
    override val categories = setOf("combat")

    override val parameters = setOf(
        TriggerParameter.EVENT
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the damage multiplier!",
            description = "The fraction of incoming damage to reflect back at the attacker. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0.2 + %level% * 0.02"
        )
        optional(
            "true_damage",
            description = "If true, damage bypasses armor and resistance effects.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "use_source",
            description = "If true, the player is attributed as the damage source.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        damageType()
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val event = data.event as? EntityDamageByEntityEvent ?: return false
        val attacker = event.damager as? LivingEntity ?: return false
        val reflected = event.finalDamage * config.getDoubleFromExpression("multiplier", data)
        val trueDamage = config.getBool("true_damage")
        val source = if (config.getBool("use_source")) data.player else null
        attacker.withDamageType(config.getDamageType()) { dealDamage(reflected, source, trueDamage) }
        return true
    }
}
