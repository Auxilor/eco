package wiki.ecohub.modules.effectssystem.internal.effect.item.level

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.points
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Multiplies a point value stored on the found item by the specified amount.
 *
 * Reads `type` and `multiplier`.
 */
object EffectMultiplyItemPoints : Effect<NoCompileData>("multiply_item_points") {
    override val description = "Multiplies a point value stored on the found item by the specified amount."
    override val categories = setOf("economy", "points")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The item point type to multiply.",
            type = ArgType.STRING
        )
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply to the item's point value. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        val type = config.getFormattedString("type", data)
        val amount = config.getDoubleFromExpression("multiplier", data)

        item.points[type] *= amount

        return true
    }
}
