package wiki.ecohub.external.bstats

import org.bstats.bukkit.Metrics
import org.bstats.charts.AdvancedBarChart
import org.bstats.charts.AdvancedPie
import org.bstats.charts.CustomChart
import org.bstats.charts.DrilldownPie
import org.bstats.charts.MultiLineChart
import org.bstats.charts.SimpleBarChart
import org.bstats.charts.SimplePie
import org.bstats.charts.SingleLineChart
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.provider.metrics.PublishPlatform
import wiki.ecohub.util.attempt
import java.util.Properties

/**
 * Sets up bStats metrics for plugins.
 */
object MetricHandler {
    /**
     * Start bStats metrics for a plugin, with its custom charts plus the active integrations and publish platform.
     *
     * @param plugin The plugin.
     */
    fun createMetrics(plugin: EcoPlugin) {
        val metrics = Metrics(plugin, plugin.bStatsId)

        for (chart in plugin.getCustomCharts()) {
            metrics.addCustomChart(toBStatsChart(chart))
        }

        metrics.addCustomChart(
            AdvancedPie("integrations_active") {
                plugin.loadedIntegrations
                    .associateWith { 1 }
                    .ifEmpty { null }
            }
        )

        metrics.addCustomChart(
            SimplePie("platform") {
                getPublishPlatform(plugin).displayName
            }
        )
    }

    private fun getPublishPlatform(plugin: EcoPlugin): PublishPlatform {
        val props = Properties()

        val label = attempt {
            plugin.javaClass.getResourceAsStream("/platform")?.use { props.load(it) }
            props.getProperty("platform")
        }.getOrElse {
            null
        } ?: return PublishPlatform.OTHER

        return PublishPlatform.fromMarkerLabel(label)
    }

    private fun toBStatsChart(chart: EcoMetricsChart): CustomChart = when (chart) {
        is EcoMetricsChart.SimplePie -> SimplePie(chart.id) { chart.supplier() }
        is EcoMetricsChart.AdvancedPie -> AdvancedPie(chart.id) { chart.supplier() }
        is EcoMetricsChart.DrilldownPie -> DrilldownPie(chart.id) { chart.supplier() }
        is EcoMetricsChart.SingleLine -> SingleLineChart(chart.id) { chart.supplier() }
        is EcoMetricsChart.MultiLine -> MultiLineChart(chart.id) { chart.supplier() }
        is EcoMetricsChart.SimpleBar -> SimpleBarChart(chart.id) { chart.supplier() }
        is EcoMetricsChart.AdvancedBar -> AdvancedBarChart(chart.id) { chart.supplier() }
    }
}
