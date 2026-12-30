package wiki.ecohub.core.time.season

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * `<season>_end`, generated for every season in seasons.yml and fired by [Seasons].
 */
class TriggerSeasonEnd(
    seasonId: String
) : Trigger("${seasonId}_end") {
    override val description = "Fires for every online player in the last minute (23:59) of ${seasonId.replace(oldChar = '_', newChar = ' ')}."

    override val categories = setOf("season")

    override val additionalInfo = listOf(
        "23:59 is in the timezone set by dates.timezone in config.yml.",
        "Only players online at that moment are triggered.",
        "Seasons are defined in seasons.yml."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )
}
