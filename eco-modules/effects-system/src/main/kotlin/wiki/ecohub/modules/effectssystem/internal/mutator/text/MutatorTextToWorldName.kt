package wiki.ecohub.modules.effectssystem.internal.mutator.text

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the name of the world that the location is in.
 *
 * Registered as the `text_to_world_name` mutator.
 */
object MutatorTextToWorldName : Mutator<NoCompileData>("text_to_world_name") {
    override val description = "Sets the text to the name of the world that the location is in."

    override val categories = setOf("chat", "world")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.LOCATION becomes TriggerParameter.TEXT
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            text = data.location?.world?.name
        )
    }
}
