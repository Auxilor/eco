package wiki.ecohub.modules.effectssystem.internal.filter.time

import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.rules.filter.DateTimeFilter

/**
 * Matches when it is one of the given days of the week.
 *
 * Registered as the `is_day_of_week` filter; its value is read from the `is_day_of_week` key.
 */
object FilterIsDayOfWeek : DateTimeFilter.Values("is_day_of_week") {
    override val description = "Matches when it is one of the given days of the week."

    override val additionalInfo = listOf(
        "Day names (friday) or numbers from 1 (Monday) to 7 (Sunday). A single value or a list.",
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    override fun compile(value: List<String>): DateTimeMatcher = DateTimeMatchers.daysOfWeek(value)
}
