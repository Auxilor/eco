package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.dealDamage
import wiki.ecohub.game.entity.withDamageType
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Strikes lightning that chains to nearby entities, dealing damage at each jump.
 *
 * Reads `jumps`, `range`, `damage`, `true_damage` and `use_source`.
 */
object EffectChainLightning : Effect<NoCompileData>("chain_lightning") {
    override val description = "Strikes lightning that chains to nearby entities, dealing damage at each jump."
    override val categories = setOf("combat", "visual")

    override val parameters = setOf(
        TriggerParameter.VICTIM,
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "jumps",
            message = "You must specify the number of jumps!",
            description = "The number of entities the lightning can chain to. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "3 + %level%"
        )
        require(
            name = "range",
            message = "You must specify the chain range!",
            description = "The maximum distance between chain targets. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        require(
            name = "damage",
            message = "You must specify the damage per jump!",
            description = "The damage dealt to each entity struck. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 1.5"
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
        val startVictim = data.victim ?: return false
        val jumps = config.getIntFromExpression("jumps", data)
        val range = config.getDoubleFromExpression("range", data)
        val damage = config.getDoubleFromExpression("damage", data)
        val player = data.player
        val trueDamage = config.getBool("true_damage")
        val source = if (config.getBool("use_source")) player else null
        val damageType = config.getDamageType()

        val hit = mutableSetOf<LivingEntity>()
        var current = startVictim

        repeat(jumps) {
            hit.add(current)
            current.world.strikeLightningEffect(current.location)
            current.withDamageType(damageType) { dealDamage(damage, source, trueDamage) }

            if (!current.location.isReachable(range)) {
                return true
            }

            val next = current.getNearbyEntities(range, range, range)
                .filterIsInstance<LivingEntity>()
                .filter { entity -> entity !in hit && entity != player }
                .minByOrNull { entity -> entity.location.distanceSquared(current.location) }
                ?: return true

            current = next
        }

        return true
    }
}
