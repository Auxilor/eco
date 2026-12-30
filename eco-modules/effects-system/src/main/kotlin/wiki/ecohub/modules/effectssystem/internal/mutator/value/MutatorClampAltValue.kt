package wiki.ecohub.modules.effectssystem.internal.mutator.value

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.injectValuesFrom
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Restricts the alt value to be between a minimum and a maximum.
 *
 * Registered as the `clamp_alt_value` mutator. Reads `min` and `max`.
 */
object MutatorClampAltValue : Mutator<NoCompileData>("clamp_alt_value") {
    override val description = "Restricts the alt value to be between a minimum and a maximum."

    override val categories = setOf("value", "meta")

    override val additionalInfo = listOf(
        "No-ops if the minimum is greater than the maximum.",
        "%value% and %altvalue% in the bounds are the live values, so they include the changes made by any mutators that ran before this one."
    )

    override val arguments = arguments {
        optional(
            "min",
            description = "The lowest that the alt value is allowed to be.",
            type = ArgType.EXPRESSION,
            default = "-Infinity",
            example = "0"
        )
        optional(
            "max",
            description = "The highest that the alt value is allowed to be.",
            type = ArgType.EXPRESSION,
            default = "Infinity",
            example = "100"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        config.injectValuesFrom(data)

        val min = if (config.has("min")) config.getDoubleFromExpression("min", data) else Double.NEGATIVE_INFINITY
        val max = if (config.has("max")) config.getDoubleFromExpression("max", data) else Double.POSITIVE_INFINITY

        if (min > max) {
            return data
        }

        return data.copy(
            altValue = data.altValue.coerceIn(minimumValue = min, maximumValue = max)
        )
    }
}
