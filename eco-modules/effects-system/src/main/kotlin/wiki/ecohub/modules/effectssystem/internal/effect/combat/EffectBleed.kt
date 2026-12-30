package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.Statistic
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.dealDamage
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.withDamageType
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.TriggerKill
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Deals damage to the victim repeatedly over a set number of ticks.
 *
 * Reads `amount`, `damage`, `interval`, `true_damage` and `use_source`.
 */
object EffectBleed : Effect<NoCompileData>("bleed") {
    override val description = "Deals damage to the victim repeatedly over a set number of ticks."
    override val categories = setOf("combat")
    override val additionalInfo = listOf("Stops when the victim dies, leaves, or respawns.")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of bleed ticks!",
            description = "The number of times damage is dealt. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "3 + %level%"
        )
        require(
            name = "damage",
            message = "You must specify the amount of damage to deal!",
            description = "The damage dealt per interval. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 0.5"
        )
        require(
            name = "interval",
            message = "You must specify the tick delay between damages!",
            description = "The number of ticks between each damage application. Supports expressions.",
            type = ArgType.EXPRESSION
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
        damageType("bleed")
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false

        val damage = config.getDoubleFromExpression("damage", data)
        val interval = config.getIntFromExpression("interval", data)
        val amount = config.getIntFromExpression("amount", data)
        val trueDamage = config.getBool("true_damage")
        val source = if (config.getBool("use_source")) data.player else null
        val damageType = config.getDamageType() ?: id

        val deaths = (victim as? Player)?.getStatistic(Statistic.DEATHS)
        var current = 0

        plugin.scheduler.onEntity(victim).runTimer({ task ->
            val finished = victim.hasDiedSince(deaths) ||
                victim.bleed(data.player, damage) { withDamageType(damageType) { dealDamage(damage, source, trueDamage) } }

            current++

            if (finished || current >= amount) {
                task.cancel()
            }
        }, interval.toLong(), interval.toLong())

        return true
    }

    private fun LivingEntity.hasDiedSince(deaths: Int?): Boolean {
        if (isDead || !isValid) {
            return true
        }

        return this is Player && getStatistic(Statistic.DEATHS) != deaths
    }

    private fun LivingEntity.bleed(player: Player?, damage: Double, deal: LivingEntity.() -> Unit): Boolean {
        val killed = damage >= health

        if (killed) {
            if (Platform.current.isPaper) {
                killer = player
            }

            if (player != null) {
                player.runOwned {
                    TriggerKill.force(
                        player,
                        this
                    )
                }
            }
        }

        deal()

        return killed
    }
}
