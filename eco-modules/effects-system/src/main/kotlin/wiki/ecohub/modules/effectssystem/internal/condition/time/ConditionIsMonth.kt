package wiki.ecohub.modules.effectssystem.internal.condition.time

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.DateTimeMatchers
import wiki.ecohub.core.time.getStringOrStrings
import wiki.ecohub.rules.condition.DateTimeCondition

/**
 * Passes when it is one of the given months.
 *
 * Registered as the `is_month` condition. Reads `month` (or `months`).
 */
object ConditionIsMonth : DateTimeCondition("is_month") {
    override val description = "Passes when it is one of the given months."

    override val arguments = arguments {
        require(
            listOf("month", "months"),
            "You must specify the months!",
            description = "Month names (december) or numbers (1-12). A single value (month) or a list (months).",
            type = ArgType.STRING_LIST,
            example = listOf("december", "january")
        )
    }

    override fun compile(config: Config): DateTimeMatcher =
        DateTimeMatchers.months(config.getStringOrStrings(listOf("month", "months")))
}
