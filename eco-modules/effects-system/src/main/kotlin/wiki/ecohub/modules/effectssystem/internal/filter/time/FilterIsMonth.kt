package wiki.ecohub.modules.effectssystem.internal.filter.time

import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.rules.filter.DateTimeFilter

/**
 * Matches when it is one of the given months.
 *
 * Registered as the `is_month` filter; its value is read from the `is_month` key.
 */
object FilterIsMonth : DateTimeFilter.Values("is_month") {
    override val description = "Matches when it is one of the given months."

    override val additionalInfo = listOf(
        "Month names (december) or numbers (1-12). A single value or a list.",
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    override fun compile(value: List<String>): DateTimeMatcher = DateTimeMatchers.months(value)
}
