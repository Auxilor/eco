package wiki.ecohub.modules.effectssystem.internal.condition.time

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.core.time.getStringOrStrings
import wiki.ecohub.rules.condition.DateTimeCondition

/**
 * Passes when it is one of the given days of the week.
 *
 * Registered as the `is_day_of_week` condition. Reads `day` (or `days`).
 */
object ConditionIsDayOfWeek : DateTimeCondition("is_day_of_week") {
    override val description = "Passes when it is one of the given days of the week."

    override val arguments = arguments {
        require(
            listOf("day", "days"),
            "You must specify the days!",
            description = "Day names (friday) or numbers from 1 (Monday) to 7 (Sunday). A single value (day) or a list (days).",
            type = ArgType.STRING_LIST,
            example = listOf("saturday", "sunday")
        )
    }

    override fun compile(config: Config): DateTimeMatcher =
        DateTimeMatchers.daysOfWeek(config.getStringOrStrings(listOf("day", "days")))
}
