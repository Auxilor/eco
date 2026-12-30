package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the location parameter to derive the block at that position.
 *
 * Registered as the `block_to_location` mutator.
 */
object MutatorBlockToLocation : Mutator<NoCompileData>("block_to_location") {
    override val description = "Sets the location parameter to derive the block at that position."

    override val categories = setOf("location", "block")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.LOCATION becomes TriggerParameter.BLOCK
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            block = data.location?.block
        )
    }
}
