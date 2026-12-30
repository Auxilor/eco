package wiki.ecohub.modules.effectssystem.internal.condition.time

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.core.time.getStringOrStrings
import wiki.ecohub.rules.condition.DateTimeCondition

/**
 * Passes when it is one of the given hours.
 *
 * Registered as the `is_hour` condition. Reads `hour` (or `hours`).
 */
object ConditionIsHour : DateTimeCondition("is_hour") {
    override val description = "Passes when it is one of the given hours."

    override val arguments = arguments {
        require(
            listOf("hour", "hours"),
            "You must specify the hours!",
            description = "Hours of the day (0-23). A single value (hour) or a list (hours).",
            type = ArgType.STRING_LIST,
            example = listOf("18", "19")
        )
    }

    override fun compile(config: Config): DateTimeMatcher =
        DateTimeMatchers.hours(config.getStringOrStrings(listOf("hour", "hours")))
}
