package wiki.ecohub.modules.effectssystem.external.plotsquared.impl

import com.plotsquared.core.events.PlotEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.plotsquared.asPlotSquaredEvent
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the PlotSquared plot involved in the trigger is in one of the given plot areas.
 *
 * Registered as the `ps_plot_area` filter. Reads the `ps_plot_area` key as the filter value.
 */
object FilterPsPlotArea : Filter<NoCompileData, Collection<String>>("ps_plot_area") {
    override val description = "Matches when the PlotSquared plot involved in the trigger is in one of the given plot areas."
    override val categories = setOf("world")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the PlotSquared plugin.",
        "Plot areas are matched by world name, or by world;area for partial plot areas.",
        "Fails when the trigger has no PlotSquared plot attached to it."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asPlotSquaredEvent<PlotEvent>() ?: return false
        val area = event.plot?.area ?: return false

        return value.containsIgnoreCase(area.toString()) || value.containsIgnoreCase(area.worldName)
    }
}
