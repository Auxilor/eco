package wiki.ecohub.provider.metrics

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class EcoMetricsChartTests {
    private val counts = mapOf("core" to 2)

    @Test
    fun `charts keep their id and data`() {
        assertEquals("text", EcoMetricsChart.simplePie("pie") { "text" }.supplier())
        assertEquals("pie", EcoMetricsChart.simplePie("pie") { null }.id)
        assertEquals(counts, EcoMetricsChart.advancedPie("pie") { counts }.supplier())
        assertEquals(mapOf("a" to counts), EcoMetricsChart.drilldownPie("pie") { mapOf("a" to counts) }.supplier())
        assertEquals(3, EcoMetricsChart.singleLine("line") { 3 }.supplier())
        assertEquals(counts, EcoMetricsChart.multiLine("line") { counts }.supplier())
        assertEquals(counts, EcoMetricsChart.simpleBar("bar") { counts }.supplier())
    }

    @Test
    fun `advanced bars keep every value`() {
        val values = intArrayOf(1, 2)
        val chart = EcoMetricsChart.advancedBar("bar") { mapOf("core" to values) }

        assertArrayEquals(values, chart.supplier()?.get("core"))
    }
}
