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
 * Adds points to a specific player point type when triggered.
 *
 * Reads `type` and `amount`.
 */
object EffectGivePoints : Effect<NoCompileData>("give_points") {
    override val description = "Adds points to a specific player point type when triggered."
    override val categories = setOf("economy", "points")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The player point type to add to.",
            type = ArgType.STRING
        )
        optional(
            "amount",
            description = "The amount of points to add to the player. Supports expressions. Defaults to 0.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "%level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        player.points.add(config.getFormattedString("type", data), config.getDoubleFromExpression("amount", data))

        return true
    }
}
