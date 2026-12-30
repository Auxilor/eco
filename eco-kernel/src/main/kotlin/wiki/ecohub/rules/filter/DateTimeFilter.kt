package wiki.ecohub.rules.filter

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.Dates
import wiki.ecohub.core.time.getStringOrStrings
import wiki.ecohub.rules.trigger.TriggerData
import java.time.LocalDateTime

/**
 * A filter on the current date or time in [Dates.zone], compiled once into a [DateTimeMatcher].
 *
 * Values that can't be read are logged as violations, and the filter never matches.
 */
abstract class DateTimeFilter<V>(
    id: String
) : Filter<DateTimeMatcher?, V>(id) {
    override val categories = setOf("date")

    /**
     * Read [value], throwing [IllegalArgumentException] if it's invalid.
     */
    protected abstract fun compile(value: V): DateTimeMatcher

    override fun makeCompileData(config: Config, context: ViolationContext, values: V): DateTimeMatcher? {
        return try {
            compile(values)
        } catch (e: IllegalArgumentException) {
            context.log(this, ConfigViolation(param = id, message = e.message ?: "Invalid value"))
            null
        }
    }

    override fun isMet(data: TriggerData, value: V, compileData: DateTimeMatcher?): Boolean = compileData?.matches(LocalDateTime.now(Dates.zone)) == true

    /**
     * A filter whose value is a single string or a list of them.
     */
    abstract class Values(
        id: String
    ) : DateTimeFilter<List<String>>(id) {
        override val valueType = ArgType.STRING_LIST

        override fun getValue(config: Config, data: TriggerData?, key: String): List<String> = config.getStringOrStrings(key)
    }

    /**
     * A filter whose value is a section with `from` and `to`.
     */
    abstract class Between(
        id: String
    ) : DateTimeFilter<Config>(id) {
        override val valueType = ArgType.ANY

        override fun getValue(config: Config, data: TriggerData?, key: String): Config = config.getSubsection(key)

        /**
         * Read the `from` and `to` values, throwing [IllegalArgumentException] if they're invalid.
         *
         * @param from The start value.
         * @param to The end value.
         * @return The matcher.
         */
        protected abstract fun compile(from: String, to: String): DateTimeMatcher

        final override fun compile(value: Config): DateTimeMatcher =
            compile(from = value.getString("from"), to = value.getString("to"))
    }
}
