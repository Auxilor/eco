package wiki.ecohub.rules.trigger.placeholder

import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.trigger.TriggerData

/**
 * The `%trigger_value%` placeholder and its aliases, from [TriggerData.value].
 */
object TriggerPlaceholderValue : TriggerPlaceholder("trigger_value") {
    /**
     * The identifiers that resolve to the trigger value.
     */
    val identifiers = listOf("trigger_value", "triggervalue", "trigger", "value", "tv", "v", "t")

    override fun createPlaceholders(data: TriggerData): Collection<NamedValue> {
        return listOf(
            NamedValue(
                identifiers,
                data.value
            )
        )
    }
}
