package wiki.ecohub.modules.effectssystem.external.plotsquared.impl

import com.plotsquared.core.events.PlotClaimedNotifyEvent
import com.plotsquared.core.events.PlotEvent
import com.plotsquared.core.events.post.PostPlayerAutoPlotEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.plotsquared.asPlotSquaredEvent
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the PlotSquared plot was, or was not, claimed with /plot auto.
 *
 * Registered as the `ps_auto_claim` filter. Reads the `ps_auto_claim` key as the filter value.
 */
object FilterPsAutoClaim : Filter<NoCompileData, Boolean>("ps_auto_claim") {
    override val description = "Matches when the PlotSquared plot was, or was not, claimed with /plot auto."
    override val categories = setOf("world")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf(
        "Requires the PlotSquared plugin.",
        "Fails when the trigger is not a PlotSquared claim."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        return when (data.event.asPlotSquaredEvent<PlotEvent>()) {
            is PostPlayerAutoPlotEvent -> value
            is PlotClaimedNotifyEvent -> !value
            else -> false
        }
    }
}
