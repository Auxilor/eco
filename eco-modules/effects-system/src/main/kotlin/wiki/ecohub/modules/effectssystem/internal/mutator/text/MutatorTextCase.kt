package wiki.ecohub.modules.effectssystem.internal.mutator.text

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Changes the capitalisation of the text.
 *
 * Registered as the `text_case` mutator. Reads `case`.
 */
object MutatorTextCase : Mutator<NoCompileData>("text_case") {
    override val description = "Changes the capitalisation of the text."

    override val categories = setOf("chat")

    override val arguments = arguments {
        require(name = "case", message = "You must specify a case! (upper, lower, or title)", getter = Config::getString) {
            it in listOf("upper", "lower", "title")
        }
        describe(
            "case",
            description = "The capitalisation to apply to the text.",
            type = ArgType.STRING,
            choices = listOf("upper", "lower", "title")
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val text = data.text ?: return data

        return data.copy(
            text = when (config.getString("case").lowercase()) {
                "upper" -> text.uppercase()
                "lower" -> text.lowercase()
                else -> text.split(" ").joinToString(" ") { word ->
                    word.replaceFirstChar { it.uppercase() }
                }
            }
        )
    }
}
