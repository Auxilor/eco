package wiki.ecohub.modules.effectssystem.internal.mutator.text

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the name of the victim.
 *
 * Registered as the `text_to_victim_name` mutator.
 */
object MutatorTextToVictimName : Mutator<NoCompileData>("text_to_victim_name") {
    override val description = "Sets the text to the name of the victim."

    override val categories = setOf("chat", "victim")

    override val additionalInfo = listOf("Uses the custom name of the victim if it has one.")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.VICTIM becomes TriggerParameter.TEXT
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val victim = data.victim ?: return data.copy(text = null)

        return data.copy(
            text = victim.customName ?: victim.name
        )
    }
}
