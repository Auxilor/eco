package wiki.ecohub.modules.progression.curve

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

private val TIERS = listOf(10.0, 50.0, 200.0)

class LevelLadderTest {
    @Test
    fun belowFirstThresholdIsTierZero() {
        assertEquals(0, LevelProgression.levelForCumulative(TIERS, 0.0))
        assertEquals(0, LevelProgression.levelForCumulative(TIERS, 9.9))
    }

    @Test
    fun thresholdsAreInclusive() {
        assertEquals(1, LevelProgression.levelForCumulative(TIERS, 10.0))
        assertEquals(3, LevelProgression.levelForCumulative(TIERS, 200.0))
    }

    @Test
    @DisplayName("beyond the last threshold caps at the last tier")
    fun `beyond last threshold caps at`() {
        assertEquals(3, LevelProgression.levelForCumulative(TIERS, 1_000_000.0))
    }

    /**
     * Implementation notes:
     * - `assertEquals(2, LevelProgression.levelForCumulative(listOf(10.0, 50.0,...`: A config with a duplicated or decreasing tier requirement must not create a tier
     *   that can be skipped past, which is what makes tier-up rewards unreachable.
     */
    @Test
    @DisplayName("non increasing thresholds end the ladder")
    fun `non increasing thresholds end`() {
        assertEquals(2, LevelProgression.levelForCumulative(listOf(10.0, 50.0, 50.0, 90.0), 100.0))
        assertEquals(2, LevelProgression.levelForCumulative(listOf(10.0, 50.0, 20.0, 90.0), 100.0))
    }

    @Test
    fun nonFiniteInputsAreSafe() {
        assertEquals(0, LevelProgression.levelForCumulative(TIERS, Double.NaN))
        assertEquals(0, LevelProgression.levelForCumulative(TIERS, Double.NEGATIVE_INFINITY))
        assertEquals(1, LevelProgression.levelForCumulative(listOf(10.0, Double.NaN, 20.0), 100.0))
    }

    @Test
    fun emptyLadderIsAlwaysTierZero() {
        assertEquals(0, LevelProgression.levelForCumulative(emptyList(), 1_000.0))
    }
}
