package wiki.ecohub.modules.effectssystem.external.plotsquared.impl

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player clears a PlotSquared plot.
 *
 * Registered as the `ps_clear_plot` trigger.
 */
object TriggerPsClearPlot : Trigger("ps_clear_plot") {
    override val description = "Fires when the player clears a PlotSquared plot."

    override val categories = setOf("world")

    override val additionalInfo = listOf(
        "Requires the PlotSquared plugin.",
        "Only fires for players who are online on this server."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The ID of the cleared plot."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT,
        TriggerParameter.EVENT
    )
}
