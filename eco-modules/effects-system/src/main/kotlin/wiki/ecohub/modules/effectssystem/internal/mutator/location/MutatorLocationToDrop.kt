package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the location to the drop's position from the trigger event.
 *
 * Registered as the `location_to_drop` mutator.
 */
object MutatorLocationToDrop : Mutator<NoCompileData>("location_to_drop") {
    override val description = "Sets the location to the drop's position from the trigger event."

    override val categories = setOf("location", "entity")

    override val additionalInfo = listOf("Only applies when the trigger event implements EditableDropEvent.")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.EVENT becomes TriggerParameter.LOCATION
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val event = data.event as? EditableDropEvent ?: return data

        return data.copy(
            location = event.dropLocation
        )
    }
}
