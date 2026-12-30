package wiki.ecohub.core.time.season

import wiki.ecohub.config.Config
import wiki.ecohub.core.time.Dates
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import java.time.LocalDate

/**
 * `is_<season>`, generated for every season in seasons.yml.
 */
class ConditionIsSeason(
    private val seasonId: String
) : Condition<NoCompileData>("is_$seasonId") {
    override val description = "Passes when it is ${seasonId.replace(oldChar = '_', newChar = ' ')}."

    override val categories = setOf("season")

    override val additionalInfo = listOf(
        "The date is worked out in the timezone set by dates.timezone in config.yml.",
        "Seasons are defined in seasons.yml."
    )

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean = Seasons.getByID(seasonId)?.isOn(LocalDate.now(Dates.zone)) == true
}
