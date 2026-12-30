package wiki.ecohub.modules.effectssystem.external.plotsquared

import com.plotsquared.core.PlotAPI
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.ConditionPsCanClaimPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.ConditionPsInOwnPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.ConditionPsInPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.ConditionPsInPlotArea
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.ConditionPsInTrustedPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.ConditionPsOnRoad
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.ConditionPsPlotCountAbove
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.ConditionPsPlotCountBelow
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.FilterPsAutoClaim
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.FilterPsPlotArea
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsAddedToPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsBuyPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsClaimPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsClearPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsEnterPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsLeavePlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsMergePlots
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsTrustedOnPlot
import wiki.ecohub.modules.effectssystem.external.plotsquared.impl.TriggerPsUnlinkPlots
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Registers the PlotSquared triggers, filters and conditions.
 *
 * On load, registers [PlotSquaredEventListener] with the PlotSquared event bus.
 */
class PlotSquaredProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(
        TriggerPsClaimPlot,
        TriggerPsMergePlots,
        TriggerPsUnlinkPlots,
        TriggerPsEnterPlot,
        TriggerPsLeavePlot,
        TriggerPsClearPlot,
        TriggerPsBuyPlot,
        TriggerPsTrustedOnPlot,
        TriggerPsAddedToPlot
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterPsAutoClaim,
        FilterPsPlotArea
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionPsInPlot,
        ConditionPsInOwnPlot,
        ConditionPsInTrustedPlot,
        ConditionPsInPlotArea,
        ConditionPsOnRoad,
        ConditionPsPlotCountAbove,
        ConditionPsPlotCountBelow,
        ConditionPsCanClaimPlot
    )

    override fun onLoad(plugin: BaseEcoPlugin) {
        super.onLoad(plugin)

        PlotAPI().registerListener(PlotSquaredEventListener)
    }
}
