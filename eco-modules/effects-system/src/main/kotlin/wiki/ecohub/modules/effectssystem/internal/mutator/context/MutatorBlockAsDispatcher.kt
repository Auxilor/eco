package wiki.ecohub.modules.effectssystem.internal.mutator.context

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.block.toDispatcher
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sets the dispatcher to the current block.
 *
 * Registered as the `block_as_dispatcher` mutator.
 */
object MutatorBlockAsDispatcher : Mutator<NoCompileData>("block_as_dispatcher") {
    override val description = "Sets the dispatcher to the current block."

    override val categories = setOf("block", "meta")

    override val additionalInfo = listOf("No-ops if the trigger data has no block.")

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            dispatcher = data.block?.toDispatcher() ?: return data
        )
    }
}
