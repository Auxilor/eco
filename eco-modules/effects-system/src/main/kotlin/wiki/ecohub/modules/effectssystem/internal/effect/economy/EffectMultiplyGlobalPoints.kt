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
 * Multiplies a global point counter by the specified amount.
 *
 * Reads `type` and `multiplier`.
 */
object EffectMultiplyGlobalPoints : Effect<NoCompileData>("multiply_global_points") {
    override val description = "Multiplies a global point counter by the specified amount."
    override val categories = setOf("economy", "points")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points!",
            description = "The global point type to multiply.",
            type = ArgType.STRING
        )
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply to the global point counter. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val type = config.getFormattedString("type", data)

        globalPoints[type] *= config.getDoubleFromExpression("multiplier", data)

        return true
    }
}
