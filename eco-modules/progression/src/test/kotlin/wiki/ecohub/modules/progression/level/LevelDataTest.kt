package wiki.ecohub.modules.progression.level

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.util.concurrent.TimeUnit
import wiki.ecohub.modules.progression.curve.LevelCurve
import wiki.ecohub.modules.progression.curve.LevelProgression

class LevelDataTest {
    /**
     * The libreforge half of the config-driven-infinite-loop finding: `LevelData.gainXP` was a
     * `while (true)` that never terminated when the curve returned <= 0. This asserts the
     * arithmetic underneath it now terminates; the ItemStack-dependent wrapper is covered by
     * the manual scenario in this task.
     */
    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("item level gain terminates on zero requirement")
    fun `item level gain terminates`() {
        val curve = LevelCurve.Formula(expression = "0", startLevel = 1, configuredMaxLevel = Int.MAX_VALUE) { _, _ -> 0.0 }
        val change = LevelProgression.progress(curve, currentLevel = 1, currentXp = 0.0, amount = 100.0)

        assertEquals(1, change.newLevel)
    }
}
