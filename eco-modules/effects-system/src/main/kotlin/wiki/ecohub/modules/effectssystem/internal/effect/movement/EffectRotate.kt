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
 * Rotates the player's yaw by a specified angle.
 *
 * Reads `angle`.
 */
object EffectRotate : Effect<NoCompileData>("rotate") {
    override val description = "Rotates the player's yaw by a specified angle."
    override val categories = setOf("movement", "player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "angle",
            message = "You must specify the angle to rotate by!",
            description = "The number of degrees to add to the player's current yaw. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        player.turnBy(config.getDoubleFromExpression("angle", data))

        return true
    }
}
