package wiki.ecohub.modules.effectssystem.internal.effect.player

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val MAX_FOOD_LEVEL = 20

/**
 * Restores a set amount of food level to the player, capped at 20.
 *
 * Reads `amount`.
 */
object EffectGiveFood : Effect<NoCompileData>("give_food") {
    override val description = "Restores a set amount of food level to the player, capped at 20."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of food to give!",
            description = "The number of food points to add to the player's hunger bar. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        player.foodLevel = (player.foodLevel + config.getIntFromExpression("amount", data))
            .coerceIn(0..MAX_FOOD_LEVEL)

        return true
    }
}
