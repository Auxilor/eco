package wiki.ecohub.modules.effectssystem.internal.effect.player

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val MAX_SATURATION = 20f

/**
 * Restores a set amount of saturation to the player, capped at 20.
 *
 * Reads `amount`.
 */
object EffectGiveSaturation : Effect<NoCompileData>("give_saturation") {
    override val description = "Restores a set amount of saturation to the player, capped at 20."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of saturation to give!",
            description = "The amount of saturation points to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        player.saturation = (player.saturation + config.getDoubleFromExpression("amount", data).toFloat())
            .coerceIn(0f..MAX_SATURATION)

        return true
    }
}
