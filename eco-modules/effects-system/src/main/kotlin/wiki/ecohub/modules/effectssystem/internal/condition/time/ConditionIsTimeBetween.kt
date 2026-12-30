package wiki.ecohub.modules.effectssystem.internal.condition.time

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.rules.condition.DateTimeCondition

/**
 * Passes when the time is between from and to (inclusive).
 *
 * Registered as the `is_time_between` condition. Reads `from` and `to`.
 */
object ConditionIsTimeBetween : DateTimeCondition("is_time_between") {
    override val description = "Passes when the time is between from and to (inclusive)."

    override val additionalInfo = listOf(
        "Wraps across midnight when to is earlier than from.",
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    override val arguments = arguments {
        require(
            name = "from",
            message = "You must specify the time to start from!",
            description = "The first time. Times as HH:MM (24 hour); to includes the whole of that minute.",
            type = ArgType.STRING,
            example = "21:30"
        )

        require(
            name = "to",
            message = "You must specify the time to end at!",
            description = "The last time. Times as HH:MM (24 hour); to includes the whole of that minute.",
            type = ArgType.STRING,
            example = "06:00"
        )
    }

    override fun compile(config: Config): DateTimeMatcher =
        DateTimeMatchers.timeBetween(from = config.getString("from"), to = config.getString("to"))
}
