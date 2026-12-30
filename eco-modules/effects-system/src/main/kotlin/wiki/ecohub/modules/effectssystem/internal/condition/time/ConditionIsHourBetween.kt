package wiki.ecohub.modules.effectssystem.internal.condition.time

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.rules.condition.DateTimeCondition

/**
 * Passes when the hour is between from and to (inclusive).
 *
 * Registered as the `is_hour_between` condition. Reads `from` and `to`.
 */
object ConditionIsHourBetween : DateTimeCondition("is_hour_between") {
    override val description = "Passes when the hour is between from and to (inclusive)."

    override val additionalInfo = listOf(
        "Wraps across midnight when to is earlier than from.",
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    override val arguments = arguments {
        require(
            name = "from",
            message = "You must specify the hour to start from!",
            description = "The first hour. Hours of the day (0-23); to includes the whole of that hour.",
            type = ArgType.STRING,
            example = "22"
        )

        require(
            name = "to",
            message = "You must specify the hour to end at!",
            description = "The last hour. Hours of the day (0-23); to includes the whole of that hour.",
            type = ArgType.STRING,
            example = "4"
        )
    }

    override fun compile(config: Config): DateTimeMatcher =
        DateTimeMatchers.hourBetween(from = config.getString("from"), to = config.getString("to"))
}
