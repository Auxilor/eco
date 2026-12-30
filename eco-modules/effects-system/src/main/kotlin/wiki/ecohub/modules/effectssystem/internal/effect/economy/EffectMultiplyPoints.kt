package wiki.ecohub.modules.effectssystem.internal.effect.economy

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.points
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Multiplies a player's point value for the specified point type by the given amount.
 *
 * Reads `type` and `multiplier`.
 */
object EffectMultiplyPoints : Effect<NoCompileData>("multiply_points") {
    override val description = "Multiplies a player's point value for the specified point type by the given amount."
    override val categories = setOf("economy", "points")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The player point type to multiply.",
            type = ArgType.STRING
        )
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply to the player's point value. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val type = config.getFormattedString("type", data)

        player.points[type] *= config.getDoubleFromExpression("multiplier", data)

        return true
    }
}
