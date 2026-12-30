package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the block parameter to use the block's location.
 *
 * Registered as the `location_to_block` mutator.
 */
object MutatorLocationToBlock : Mutator<NoCompileData>("location_to_block") {
    override val description = "Sets the block parameter to use the block's location."

    override val categories = setOf("location", "block")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.BLOCK becomes TriggerParameter.LOCATION
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            location = data.block?.location
        )
    }
}
