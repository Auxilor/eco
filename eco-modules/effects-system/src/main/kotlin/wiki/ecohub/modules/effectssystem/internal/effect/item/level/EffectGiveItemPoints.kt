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
 * Adds points to a specific point type on the triggering item.
 *
 * Reads `type` and `amount`.
 */
object EffectGiveItemPoints : Effect<NoCompileData>("give_item_points") {
    override val description = "Adds points to a specific point type on the triggering item."
    override val categories = setOf("economy", "points")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The item point type to add to.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount of points!",
            description = "The amount of points to add to the item. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 5"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        val type = config.getFormattedString("type", data)
        val amount = config.getDoubleFromExpression("amount", data)

        item.points[type] += amount

        return true
    }
}
