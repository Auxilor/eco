package wiki.ecohub.modules.effectssystem.internal.mutator.context

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.toDispatcher
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sets the dispatcher to the current location.
 *
 * Registered as the `location_as_dispatcher` mutator.
 */
object MutatorLocationAsDispatcher : Mutator<NoCompileData>("location_as_dispatcher") {
    override val description = "Sets the dispatcher to the current location."

    override val categories = setOf("location", "meta")

    override val additionalInfo = listOf("No-ops if the trigger data has no location.")

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            dispatcher = data.location?.toDispatcher() ?: return data
        )
    }
}
