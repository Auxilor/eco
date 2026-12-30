package wiki.ecohub.modules.effectssystem.internal.effect.movement

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Multiplies the player's current velocity vector by the specified factor.
 *
 * Reads `multiplier`.
 */
object EffectMultiplyVelocity : Effect<NoCompileData>("multiply_velocity") {
    override val description = "Multiplies the player's current velocity vector by the specified factor."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the velocity multiplier!",
            description = "The factor to multiply all velocity components by (e.g. 2 = double speed). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        player.velocity = player.velocity.multiply(config.getDoubleFromExpression("multiplier", data))

        return true
    }
}
