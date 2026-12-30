package wiki.ecohub.modules.effectssystem.internal.effect.player

import org.bukkit.Bukkit
import org.bukkit.event.entity.EntityRegainHealthEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Heals the player by the specified amount, capped at their maximum health.
 *
 * Reads `amount` and `trigger_heal`.
 */
object EffectGiveHealth : Effect<NoCompileData>("give_health") {
    override val description = "Heals the player by the specified amount, capped at their maximum health."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of health to give!",
            description = "The amount of health points to restore. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
        )
        optional(
            "trigger_heal",
            description = "If true, fires an EntityRegainHealthEvent and respects cancellation (e.g. for Mending). Defaults to false.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val maxHealth = player.getAttributeValue("minecraft:max_health") ?: return false

        if (config.getBoolOrNull("trigger_heal") == true) {
            val missingHealth = maxHealth - player.health

            if (missingHealth <= 0) return false

            val requestedAmount = config.getDoubleFromExpression("amount", data)
            val actualAmount = requestedAmount.coerceAtMost(missingHealth)

            val event = EntityRegainHealthEvent(player, actualAmount, EntityRegainHealthEvent.RegainReason.CUSTOM)
            Bukkit.getPluginManager().callEvent(event)

            if (event.isCancelled) return false

            player.health = (player.health + event.amount).coerceAtMost(maxHealth)
        } else {
            player.health = (player.health + config.getDoubleFromExpression("amount", data)).coerceAtMost(maxHealth)
        }

        return true
    }
}
