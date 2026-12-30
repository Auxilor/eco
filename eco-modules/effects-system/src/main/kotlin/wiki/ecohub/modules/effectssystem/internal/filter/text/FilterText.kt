package wiki.ecohub.modules.effectssystem.internal.filter.text

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the trigger text exactly matches one of the given values.
 *
 * Registered as the `text` filter; its value is read from the `text` key.
 */
object FilterText : Filter<NoCompileData, Collection<String>>("text") {
    override val description = "Matches when the trigger text exactly matches one of the given values."
    override val categories = setOf("meta")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when no text is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val text = data.text ?: return true

        return value.containsIgnoreCase(text)
    }
}
