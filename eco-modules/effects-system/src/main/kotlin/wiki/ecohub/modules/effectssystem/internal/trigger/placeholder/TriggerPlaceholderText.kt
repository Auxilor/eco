package wiki.ecohub.modules.effectssystem.internal.trigger.placeholder

import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.placeholder.TriggerPlaceholder

/**
 * Placeholder `%text%`, also `%string%` and `%message%`: the trigger's text value.
 */
object TriggerPlaceholderText : TriggerPlaceholder("text") {
    override fun createPlaceholders(data: TriggerData): Collection<NamedValue> {
        val text = data.text ?: return emptyList()

        return listOf(
            NamedValue(
                listOf("text", "string", "message"),
                text
            )
        )
    }
}
