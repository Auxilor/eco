package wiki.ecohub.core.time.holiday

import wiki.ecohub.config.Config
import wiki.ecohub.core.time.Dates
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import java.time.LocalDate

/**
 * `is_<holiday>`, generated for every holiday in holidays.yml.
 */
class ConditionIsHoliday(
    private val holidayId: String
) : Condition<NoCompileData>("is_$holidayId") {
    override val description = "Passes when it is ${holidayId.replace(oldChar = '_', newChar = ' ')}."

    override val categories = setOf("holiday")

    override val additionalInfo = listOf(
        "The date is worked out in the timezone set by dates.timezone in config.yml.",
        "Holidays are defined in holidays.yml."
    )

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean = Holidays.getByID(holidayId)?.isOn(LocalDate.now(Dates.zone)) == true
}
