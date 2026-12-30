package wiki.ecohub.modules.effectssystem.internal.condition.time

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.core.time.getStringOrStrings
import wiki.ecohub.rules.condition.DateTimeCondition

/**
 * Passes when it is one of the given days of the month.
 *
 * Registered as the `is_day_of_month` condition. Reads `day` (or `days`).
 */
object ConditionIsDayOfMonth : DateTimeCondition("is_day_of_month") {
    override val description = "Passes when it is one of the given days of the month."

    override val arguments = arguments {
        require(
            listOf("day", "days"),
            "You must specify the days!",
            description = "Days of the month (1-31). A single value (day) or a list (days).",
            type = ArgType.STRING_LIST,
            example = listOf("1", "15")
        )
    }

    override fun compile(config: Config): DateTimeMatcher =
        DateTimeMatchers.daysOfMonth(config.getStringOrStrings(listOf("day", "days")))
}
