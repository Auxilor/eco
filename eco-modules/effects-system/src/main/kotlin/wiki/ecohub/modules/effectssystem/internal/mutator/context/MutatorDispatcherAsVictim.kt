package wiki.ecohub.modules.effectssystem.internal.mutator.context

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the victim to the current dispatcher.
 *
 * Registered as the `dispatcher_as_victim` mutator.
 */
object MutatorDispatcherAsVictim : Mutator<NoCompileData>("dispatcher_as_victim") {
    override val description = "Sets the victim to the current dispatcher."

    override val categories = setOf("victim", "meta")

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.VICTIM)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            victim = data.dispatcher.get()
        )
    }
}
