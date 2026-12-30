package wiki.ecohub.modules.effectssystem.internal.effect.player

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Restores a set number of air ticks (oxygen) to the player's air supply.
 *
 * Reads `amount`.
 */
object EffectGiveOxygen : Effect<NoCompileData>("give_oxygen") {
    override val description = "Restores a set number of air ticks (oxygen) to the player's air supply."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of oxygen to give!",
            description = "The number of air ticks to add to the player's remaining air. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        player.remainingAir += config.getIntFromExpression("amount", data)

        return true
    }
}
