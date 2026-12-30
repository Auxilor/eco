package wiki.ecohub.rules.condition

import wiki.ecohub.config.ArgumentMeta
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.time.DateTimeMatcher
import wiki.ecohub.core.time.Dates
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import java.time.LocalDateTime

/**
 * A condition on the current date or time in [Dates.zone], compiled once into a [DateTimeMatcher].
 *
 * Args that can't be read are logged as violations, and the condition never passes.
 */
abstract class DateTimeCondition(
    id: String
) : Condition<DateTimeMatcher?>(id) {
    override val categories = setOf("date")

    override val additionalInfo = listOf(
        "The date and time are worked out in the timezone set by dates.timezone in config.yml."
    )

    /**
     * Read the args in [config], throwing [IllegalArgumentException] if they're invalid.
     */
    protected abstract fun compile(config: Config): DateTimeMatcher

    override fun makeCompileData(config: Config, context: ViolationContext): DateTimeMatcher? {
        return try {
            compile(config)
        } catch (e: IllegalArgumentException) {
            val param = arguments.docs.filterIsInstance<ArgumentMeta.Regular>().firstOrNull()?.run { names.first() } ?: id
            context.log(this, ConfigViolation(param, e.message ?: "Invalid value"))
            null
        }
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: DateTimeMatcher?
    ): Boolean = compileData?.matches(LocalDateTime.now(Dates.zone)) == true
}
