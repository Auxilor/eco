package wiki.ecohub.modules.effectssystem.internal.effect.combat

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.dealDamage
import wiki.ecohub.game.entity.withDamageType
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Strikes the victim with lightning, dealing a configurable amount of damage.
 *
 * Reads `damage`, `true_damage` and `use_source`.
 */
object EffectSmite : Effect<NoCompileData>("smite") {
    override val description = "Strikes the victim with lightning, dealing a configurable amount of damage."
    override val categories = setOf("combat", "world")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "damage",
            message = "You must specify the damage to deal!",
            description = "The amount of damage the lightning strike deals to the victim. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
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
        val victim = data.victim ?: return false
        val damage = config.getDoubleFromExpression("damage", data.player)
        val useSource = config.getBool("use_source")

        victim.world.strikeLightningEffect(victim.location)
        victim.withDamageType(config.getDamageType()) {
            dealDamage(
                damage,
                if (useSource) data.player else null,
                config.getBool("true_damage")
            )
        }

        return true
    }
}
