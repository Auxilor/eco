package wiki.ecohub.modules.effectssystem.internal.mutator.context

import org.bukkit.block.Block
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the block to the current dispatcher.
 *
 * Registered as the `dispatcher_as_block` mutator.
 */
object MutatorDispatcherAsBlock : Mutator<NoCompileData>("dispatcher_as_block") {
    override val description = "Sets the block to the current dispatcher."

    override val categories = setOf("block", "meta")

    override val additionalInfo = listOf("No-ops if the dispatcher is not a block.")

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.BLOCK)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            block = data.dispatcher.get<Block>() ?: return data
        )
    }
}
