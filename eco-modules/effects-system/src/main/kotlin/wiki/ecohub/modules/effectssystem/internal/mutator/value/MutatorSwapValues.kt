package wiki.ecohub.modules.effectssystem.internal.mutator.value

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Swaps the value and the alt value around.
 *
 * Registered as the `swap_values` mutator.
 */
object MutatorSwapValues : Mutator<NoCompileData>("swap_values") {
    override val description = "Swaps the value and the alt value around."

    override val categories = setOf("value", "meta")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.VALUE becomes TriggerParameter.ALT_VALUE
        TriggerParameter.ALT_VALUE becomes TriggerParameter.VALUE
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            value = data.altValue,
            altValue = data.value
        )
    }
}
