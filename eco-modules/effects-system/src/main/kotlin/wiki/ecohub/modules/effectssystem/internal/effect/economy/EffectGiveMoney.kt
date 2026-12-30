package wiki.ecohub.modules.effectssystem.internal.effect.economy

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.balance
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Deposits money into the player's economy balance when triggered.
 *
 * Reads `amount`.
 */
object EffectGiveMoney : Effect<NoCompileData>("give_money") {
    override val description = "Deposits money into the player's economy balance when triggered."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of money to give!",
            description = "The amount of money to deposit into the player's balance. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        player.balance += config.getDoubleFromExpression("amount", data)

        return true
    }
}
