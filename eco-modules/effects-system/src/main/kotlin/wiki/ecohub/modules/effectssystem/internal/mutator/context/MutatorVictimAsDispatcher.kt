package wiki.ecohub.modules.effectssystem.internal.mutator.context

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sets the dispatcher to the current victim.
 *
 * Registered as the `victim_as_dispatcher` mutator.
 */
object MutatorVictimAsDispatcher : Mutator<NoCompileData>("victim_as_dispatcher") {
    override val description = "Sets the dispatcher to the current victim."

    override val categories = setOf("victim", "meta")

    override val additionalInfo = listOf("No-ops if the trigger data has no victim.")

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            dispatcher = data.victim?.toDispatcher() ?: return data
        )
    }
}
