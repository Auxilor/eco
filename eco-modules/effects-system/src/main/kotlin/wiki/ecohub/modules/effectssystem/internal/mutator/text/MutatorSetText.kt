package wiki.ecohub.modules.effectssystem.internal.mutator.text

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to a fixed value, with placeholders.
 *
 * Registered as the `set_text` mutator. Reads `text`.
 */
object MutatorSetText : Mutator<NoCompileData>("set_text") {
    override val description = "Sets the text to a fixed value, with placeholders."

    override val categories = setOf("chat", "meta")

    override val arguments = arguments {
        require(
            name = "text",
            message = "You must specify the text!",
            description = "The text to set, supporting placeholders.",
            type = ArgType.STRING,
            example = "%player_name% is level %level%"
        )
    }

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.TEXT)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            text = config.getFormattedString("text", data)
        )
    }
}
