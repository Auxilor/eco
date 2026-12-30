package wiki.ecohub.modules.effectssystem.internal.condition.time

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.rules.condition.DateTimeCondition

/**
 * Passes when the date is between from and to (inclusive).
 *
 * Registered as the `is_date_between` condition. Reads `from` and `to`.
 */
object ConditionIsDateBetween : DateTimeCondition("is_date_between") {
    override val description = "Passes when the date is between from and to (inclusive)."

    override val additionalInfo = listOf(
        "An MM-DD range wraps across new year when to is earlier than from.",
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    override val arguments = arguments {
        require(
            name = "from",
            message = "You must specify the date to start from!",
            description = "The first date. Dates as MM-DD (every year) or YYYY-MM-DD (one date only); from and to must use the same format.",
            type = ArgType.STRING,
            example = "12-20"
        )

        require(
            name = "to",
            message = "You must specify the date to end at!",
            description = "The last date. Dates as MM-DD (every year) or YYYY-MM-DD (one date only); from and to must use the same format.",
            type = ArgType.STRING,
            example = "01-05"
        )
    }

    override fun compile(config: Config): DateTimeMatcher =
        DateTimeMatchers.dateBetween(from = config.getString("from"), to = config.getString("to"))
}
