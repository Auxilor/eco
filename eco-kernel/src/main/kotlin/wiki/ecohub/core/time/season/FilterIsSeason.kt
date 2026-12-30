package wiki.ecohub.core.time.season

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.time.Dates
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import java.time.LocalDate

/**
 * `is_<season>`, generated for every season in seasons.yml.
 */
class FilterIsSeason(
    private val seasonId: String
) : Filter<NoCompileData, Boolean>("is_$seasonId") {
    override val description = "Matches when it is (or is not) ${seasonId.replace(oldChar = '_', newChar = ' ')}."
    override val categories = setOf("season")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf(
        "The date is worked out in the timezone set by dates.timezone in config.yml.",
        "Seasons are defined in seasons.yml."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val isOn = Seasons.getByID(seasonId)?.isOn(LocalDate.now(Dates.zone)) == true
        return isOn == value
    }
}
