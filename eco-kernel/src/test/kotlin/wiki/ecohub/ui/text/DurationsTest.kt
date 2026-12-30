package wiki.ecohub.ui.text

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals

class DurationsTest {
    @Test
    fun clockWithHours() {
        assertEquals("00:00:00", formatClock(0))
        assertEquals("00:00:00", formatClock(-5))
        assertEquals("01:02:03", formatClock(3723))
        assertEquals("100:00:00", formatClock(360_000))
    }

    @Test
    fun clockWithoutHours() {
        assertEquals("0:00", formatClock(0, hours = false))
        assertEquals("2:05", formatClock(125, hours = false))
        assertEquals("75:00", formatClock(4500, hours = false))
    }

    @Test
    fun compactKeepsUnits() {
        assertEquals("0s", formatCompactDuration(0))
        assertEquals("3s", formatCompactDuration(3))
        assertEquals("5m 3s", formatCompactDuration(303))
        assertEquals("1h 0m 3s", formatCompactDuration(3603))
        assertEquals("30h 0m 0s", formatCompactDuration(108_000))
    }

    @Test
    fun compactTwoParts() {
        assertEquals("2h 0m", formatCompactDuration(7203, maxParts = 2))
        assertEquals("1m 5s", formatCompactDuration(65, maxParts = 2))
        assertEquals("9s", formatCompactDuration(9, maxParts = 2))
    }

    @Test
    fun compactSkippingZeros() {
        val units = listOf(DurationUnit.MONTH, DurationUnit.DAY, DurationUnit.HOUR, DurationUnit.MINUTE)

        assertEquals("0m", formatCompactDuration(0, units, skipZeroUnits = true))
        assertEquals("1mo 0m", formatCompactDuration(30L * 86_400, units, skipZeroUnits = true))
        assertEquals("1mo 3h 5m", formatCompactDuration(30L * 86_400 + 3 * 3600 + 5 * 60, units, skipZeroUnits = true))
        assertEquals("2d 1h 0m", formatCompactDuration(2L * 86_400 + 3600, units, skipZeroUnits = true))
    }
}
