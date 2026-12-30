package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the location to the dispatcher's current position.
 *
 * Registered as the `location_to_dispatcher` mutator.
 */
object MutatorLocationToDispatcher : Mutator<NoCompileData>("location_to_dispatcher") {
    override val description = "Sets the location to the dispatcher's current position."

    override val categories = setOf("location", "meta")

    override val additionalInfo = listOf("No-ops if the dispatcher has no location, e.g. the global dispatcher.")

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.LOCATION)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            location = data.dispatcher.location ?: return data
        )
    }
}
