package wiki.ecohub.modules.effectssystem.internal.filter.time

import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.rules.filter.DateTimeFilter

/**
 * Matches when the date is between from and to (inclusive).
 *
 * Registered as the `is_date_between` filter; its value is read from the `is_date_between` key.
 */
object FilterIsDateBetween : DateTimeFilter.Between("is_date_between") {
    override val description = "Matches when the date is between from and to (inclusive)."

    override val additionalInfo = listOf(
        "Set from and to beneath the filter, e.g. is_date_between: { from: \"12-20\", to: \"01-05\" }.",
        "Dates as MM-DD (every year) or YYYY-MM-DD (one date only); from and to must use the same format.",
        "An MM-DD range wraps across new year when to is earlier than from.",
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    override fun compile(from: String, to: String): DateTimeMatcher = DateTimeMatchers.dateBetween(from, to)
}
