package wiki.ecohub.modules.effectssystem.external.plotsquared.impl

import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player leaves a PlotSquared plot.
 *
 * Registered as the `ps_leave_plot` trigger.
 */
object TriggerPsLeavePlot : Trigger("ps_leave_plot") {
    override val description = "Fires when the player leaves a PlotSquared plot."

    override val categories = setOf("movement")

    override val additionalInfo = listOf(
        "Requires the PlotSquared plugin.",
        "Only fires for players who are online on this server."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The ID of the plot that was left."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT,
        TriggerParameter.EVENT
    )
}
