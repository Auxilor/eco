package wiki.ecohub.modules.effectssystem.internal.filter.time

import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.rules.filter.DateTimeFilter

/**
 * Matches when it is one of the given hours.
 *
 * Registered as the `is_hour` filter; its value is read from the `is_hour` key.
 */
object FilterIsHour : DateTimeFilter.Values("is_hour") {
    override val description = "Matches when it is one of the given hours."

    override val additionalInfo = listOf(
        "Hours of the day (0-23). A single value or a list.",
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    override fun compile(value: List<String>): DateTimeMatcher = DateTimeMatchers.hours(value)
}
