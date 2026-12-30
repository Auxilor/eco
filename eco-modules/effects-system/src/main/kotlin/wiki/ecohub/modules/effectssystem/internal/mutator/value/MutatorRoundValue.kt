package wiki.ecohub.modules.effectssystem.internal.mutator.value

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.roundValue
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Rounds the value to a whole number.
 *
 * Registered as the `round_value` mutator. Reads `mode`.
 */
object MutatorRoundValue : Mutator<NoCompileData>("round_value") {
    override val description = "Rounds the value to a whole number."

    override val categories = setOf("value", "meta")

    override val arguments = arguments {
        optional(
            "mode",
            description = "How to round the value.",
            type = ArgType.STRING,
            default = "nearest",
            choices = listOf("nearest", "up", "down"),
            example = "down"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val mode = if (config.has("mode")) config.getString("mode") else "nearest"

        return data.copy(
            value = roundValue(data.value, mode)
        )
    }
}
