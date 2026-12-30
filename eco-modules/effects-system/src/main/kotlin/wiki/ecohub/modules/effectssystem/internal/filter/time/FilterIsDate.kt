package wiki.ecohub.modules.effectssystem.internal.filter.time

import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.rules.filter.DateTimeFilter

/**
 * Matches when it is one of the given dates.
 *
 * Registered as the `is_date` filter; its value is read from the `is_date` key.
 */
object FilterIsDate : DateTimeFilter.Values("is_date") {
    override val description = "Matches when it is one of the given dates."

    override val additionalInfo = listOf(
        "Dates as MM-DD (every year) or YYYY-MM-DD (one date only). A single value or a list.",
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    override fun compile(value: List<String>): DateTimeMatcher = DateTimeMatchers.dates(value)
}
