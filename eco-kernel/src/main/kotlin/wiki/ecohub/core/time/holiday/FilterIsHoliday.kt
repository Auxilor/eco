package wiki.ecohub.core.time.holiday

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.time.Dates
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import java.time.LocalDate

/**
 * `is_<holiday>`, generated for every holiday in holidays.yml.
 */
class FilterIsHoliday(
    private val holidayId: String
) : Filter<NoCompileData, Boolean>("is_$holidayId") {
    override val description = "Matches when it is (or is not) ${holidayId.replace(oldChar = '_', newChar = ' ')}."
    override val categories = setOf("holiday")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf(
        "The date is worked out in the timezone set by dates.timezone in config.yml.",
        "Holidays are defined in holidays.yml."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val isOn = Holidays.getByID(holidayId)?.isOn(LocalDate.now(Dates.zone)) == true
        return isOn == value
    }
}
