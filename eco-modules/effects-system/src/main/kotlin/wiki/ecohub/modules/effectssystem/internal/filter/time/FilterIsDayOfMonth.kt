package wiki.ecohub.modules.effectssystem.internal.filter.time

import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.rules.filter.DateTimeFilter

/**
 * Matches when it is one of the given days of the month.
 *
 * Registered as the `is_day_of_month` filter; its value is read from the `is_day_of_month` key.
 */
object FilterIsDayOfMonth : DateTimeFilter.Values("is_day_of_month") {
    override val description = "Matches when it is one of the given days of the month."

    override val additionalInfo = listOf(
        "Days of the month (1-31). A single value or a list.",
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    override fun compile(value: List<String>): DateTimeMatcher = DateTimeMatchers.daysOfMonth(value)
}
