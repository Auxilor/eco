package wiki.ecohub.modules.effectssystem.internal.filter.text

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the trigger text contains one of the given substrings.
 *
 * Registered as the `text_contains` filter; its value is read from the `text_contains` key.
 */
object FilterTextContains : Filter<NoCompileData, Collection<String>>("text_contains") {
    override val description = "Matches when the trigger text contains one of the given substrings."
    override val categories = setOf("meta")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when no text is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val text = data.text ?: return true

        val lowerText = text.lowercase()
        return value.any { test -> lowerText.contains(test.lowercase()) }
    }
}
