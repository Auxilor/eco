package wiki.ecohub.modules.effectssystem.internal.condition.time

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.core.time.getStringOrStrings
import wiki.ecohub.rules.condition.DateTimeCondition

/**
 * Passes when it is one of the given dates.
 *
 * Registered as the `is_date` condition. Reads `date` (or `dates`).
 */
object ConditionIsDate : DateTimeCondition("is_date") {
    override val description = "Passes when it is one of the given dates."

    override val arguments = arguments {
        require(
            listOf("date", "dates"),
            "You must specify the dates!",
            description = "Dates as MM-DD (every year) or YYYY-MM-DD (one date only). A single value (date) or a list (dates).",
            type = ArgType.STRING_LIST,
            example = listOf("12-25", "2026-10-31")
        )
    }

    override fun compile(config: Config): DateTimeMatcher =
        DateTimeMatchers.dates(config.getStringOrStrings(listOf("date", "dates")))
}
