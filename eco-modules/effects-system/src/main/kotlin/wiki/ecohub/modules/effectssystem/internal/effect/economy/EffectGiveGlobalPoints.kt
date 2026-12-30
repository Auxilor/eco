package wiki.ecohub.modules.effectssystem.internal.effect.economy

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.price.globalPoints
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Adds points to a global (server-wide) point counter when triggered.
 *
 * Reads `type` and `amount`.
 */
object EffectGiveGlobalPoints : Effect<NoCompileData>("give_global_points") {
    override val description = "Adds points to a global (server-wide) point counter when triggered."
    override val categories = setOf("economy", "points")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The global point type to add to.",
            type = ArgType.STRING
        )
        optional(
            "amount",
            description = "The amount of global points to add. Supports expressions. Defaults to 0.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "%level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        globalPoints.add(config.getFormattedString("type", data), config.getDoubleFromExpression("amount", data))

        return true
    }
}
