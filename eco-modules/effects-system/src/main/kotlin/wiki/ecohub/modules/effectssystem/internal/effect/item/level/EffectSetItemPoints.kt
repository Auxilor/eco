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
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets a point value on the trigger item to a specific amount.
 *
 * Reads `type` and `amount`.
 */
object EffectSetItemPoints : Effect<NoCompileData>("set_item_points") {
    override val description = "Sets a point value on the trigger item to a specific amount."
    override val categories = setOf("economy", "points")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The item point type to set.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount of points!",
            description = "The value to set the item point counter to. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        item.points[config.getFormattedString("type", data)] = config.getDoubleFromExpression("amount", data)

        return true
    }
}
