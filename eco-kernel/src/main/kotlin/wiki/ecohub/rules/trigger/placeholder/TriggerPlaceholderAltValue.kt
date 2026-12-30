package wiki.ecohub.rules.trigger.placeholder

import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.trigger.TriggerData

/**
 * The `%alt_trigger_value%` placeholder and its aliases, from [TriggerData.altValue].
 */
object TriggerPlaceholderAltValue : TriggerPlaceholder("alt_trigger_value") {
    /**
     * The identifiers that resolve to the alt trigger value.
     */
    val identifiers = listOf("alt_trigger_value", "alttriggervalue", "alttrigger", "altvalue", "atv", "av", "at")

    override fun createPlaceholders(data: TriggerData): Collection<NamedValue> {
        return listOf(
            NamedValue(
                identifiers,
                data.altValue
            )
        )
    }
}
