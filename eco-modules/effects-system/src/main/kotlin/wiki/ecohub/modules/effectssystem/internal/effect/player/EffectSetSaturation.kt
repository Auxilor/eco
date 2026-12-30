package wiki.ecohub.modules.effectssystem.internal.effect.player

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the player's food saturation to a specific value.
 *
 * Reads `amount`.
 */
object EffectSetSaturation : Effect<NoCompileData>("set_saturation") {
    override val description = "Sets the player's food saturation to a specific value."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of saturation to set!",
            description = "The saturation level to set for the player. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        player.saturation = config.getDoubleFromExpression("amount", data).toFloat()

        return true
    }
}
