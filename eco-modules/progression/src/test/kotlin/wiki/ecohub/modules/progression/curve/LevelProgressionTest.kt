package wiki.ecohub.modules.progression.curve

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.util.concurrent.TimeUnit

class LevelProgressionTest {
    private fun flat(cost: Double): LevelCurve = LevelCurve.Formula(expression = "x", startLevel = 1, configuredMaxLevel = Int.MAX_VALUE) { _, _ -> cost }

    @Test
    @DisplayName("banked xp below the requirement does not level")
    fun `banked xp below requirement`() {
        val change = LevelProgression.progress(curve = flat(100.0), currentLevel = 1, currentXp = 0.0, amount = 40.0)

        assertEquals(1, change.newLevel)
        assertEquals(40.0, change.newXp)
        assertNull(change.levelsGained)
        assertEquals(StopReason.NOT_ENOUGH_XP, change.stopReason)
    }

    @Test
    @DisplayName("crossing one level carries the remainder")
    fun `crossing one level carries`() {
        val change = LevelProgression.progress(curve = flat(100.0), currentLevel = 1, currentXp = 0.0, amount = 130.0)

        assertEquals(2, change.newLevel)
        assertEquals(30.0, change.newXp)
        assertEquals(2, change.levelsGained!!.first)
        assertEquals(2, change.levelsGained.last)
    }

    /**
     * Implementation notes:
     * - `val change = LevelProgression.progress(curve = flat(100.0), currentLev...`: Each crossed level must be reported so the caller can fire one event and one reward
     *   per level; a multi-level grant must not swallow the levels in between.
     */
    @Test
    @DisplayName("progress reports every crossed level")
    fun `progress reports crossed level`() {
        val change = LevelProgression.progress(curve = flat(100.0), currentLevel = 1, currentXp = 0.0, amount = 350.0)

        assertEquals(4, change.newLevel)
        assertEquals(50.0, change.newXp)
        assertEquals(2, change.levelsGained!!.first)
        assertEquals(4, change.levelsGained.last)
    }

    /**
     * Implementation notes:
     * - `val change = LevelProgression.progress(curve = flat(0.0), currentLevel...`: The recursion bomb. Previously: infinite recursion -> StackOverflowError.
     */
    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("progress terminates on zero requirement")
    fun `progress terminates zero`() {
        val change = LevelProgression.progress(curve = flat(0.0), currentLevel = 1, currentXp = 0.0, amount = 1.0)

        assertEquals(1, change.newLevel)
        assertEquals(1.0, change.newXp)
        assertNull(change.levelsGained)
        assertEquals(StopReason.INVALID_REQUIREMENT, change.stopReason)
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("progress terminates on negative requirement")
    fun `progress terminates negative`() {
        val change = LevelProgression.progress(curve = flat(-10.0), currentLevel = 1, currentXp = 0.0, amount = 1.0)

        assertEquals(1, change.newLevel)
        assertEquals(StopReason.INVALID_REQUIREMENT, change.stopReason)
    }

    /**
     * Implementation notes:
     * - `val change = LevelProgression.progress(curve = flat(Double.NaN), curre...`: Distinct from the <= 0 case: `xp >= NaN` is always false, which previously meant
     *   level-ups silently never happened rather than happening forever.
     */
    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("nan requirement stops with invalid curve")
    fun `nan requirement stops invalid`() {
        val change = LevelProgression.progress(curve = flat(Double.NaN), currentLevel = 1, currentXp = 0.0, amount = 1_000_000.0)

        assertEquals(1, change.newLevel)
        assertEquals(StopReason.INVALID_REQUIREMENT, change.stopReason)
    }

    /**
     * Implementation notes:
     * - `val change = LevelProgression.progress(curve = flat(0.0), currentLevel...`: EcoSkills' max-level default is Int.MAX_VALUE, so termination must not rely on it.
     */
    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("progress terminates with int max level and bad curve")
    fun `progress terminates int max`() {
        val change = LevelProgression.progress(curve = flat(0.0), currentLevel = 1, currentXp = 0.0, amount = Double.MAX_VALUE)

        assertEquals(1, change.newLevel)
        assertEquals(StopReason.INVALID_REQUIREMENT, change.stopReason)
    }

    /**
     * Implementation notes:
     * - `val change = LevelProgression.progress(curve = flat(1.0), currentLevel...`: 100k levels in one grant: a loop handles this, recursion would overflow.
     */
    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    @DisplayName("progress crosses many levels without stack growth")
    fun `progress crosses many levels`() {
        val change = LevelProgression.progress(curve = flat(1.0), currentLevel = 1, currentXp = 0.0, amount = 100_000.0)

        assertEquals(100_001, change.newLevel)
        assertEquals(0.0, change.newXp)
    }

    /**
     * Implementation notes:
     * - `val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0, 100.0), ...`: Leftover XP is BANKED at max level by default, not cleared. EcoSkills, EcoJobs and
     *   EcoPets all keep accumulating past max today, and `clearXpAtMaxLevel` defaults to
     *   false so a caller who does not think about it keeps that behaviour; EcoMinions
     *   passes true. There is exactly one policy and it is the flag - an earlier draft of
     *   this plan cleared on "crossed into max" but banked on "already at max", which no
     *   implementation can satisfy alongside freeFirstLevelIsAppliedOnlyOnce below.
     */
    @Test
    @DisplayName("progress stops at max level and banks the remainder")
    fun `progress stops at max level`() {
        val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0, 100.0), 1, null, false)
        val change = LevelProgression.progress(curve, currentLevel = 1, currentXp = 0.0, amount = 100_000.0)

        assertEquals(3, change.newLevel)
        assertEquals(99_800.0, change.newXp, "leftover xp is banked by default")
        assertEquals(StopReason.MAX_LEVEL, change.stopReason)

        val cleared = LevelProgression.progress(curve, currentLevel = 1, currentXp = 0.0, amount = 100_000.0, clearXpAtMaxLevel = true)
        assertEquals(0.0, cleared.newXp, "clearXpAtMaxLevel discards it instead")
    }

    @Test
    fun alreadyAtMaxLevelIsANoOp() {
        val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0), 1, null, false)
        val change = LevelProgression.progress(curve, currentLevel = 2, currentXp = 0.0, amount = 500.0)

        assertEquals(2, change.newLevel)
        assertNull(change.levelsGained)
        assertEquals(StopReason.MAX_LEVEL, change.stopReason)
    }

    @Test
    fun zeroAndNegativeGrantsAreNoOps() {
        assertEquals(1, LevelProgression.progress(curve = flat(100.0), currentLevel = 1, currentXp = 10.0, amount = 0.0).newLevel)
        assertEquals(10.0, LevelProgression.progress(curve = flat(100.0), currentLevel = 1, currentXp = 10.0, amount = 0.0).newXp)
        assertEquals(
            10.0,
            LevelProgression.progress(curve = flat(100.0), currentLevel = 1, currentXp = 10.0, amount = -50.0).newXp,
            "a negative grant must not reduce banked xp through this path"
        )
    }

    @Test
    @DisplayName("free first level is reached by any grant")
    fun `free first level reached by`() {
        val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0, 200.0), 0, null, true)
        val change = LevelProgression.progress(curve, currentLevel = 0, currentXp = 0.0, amount = 0.001)

        assertEquals(1, change.newLevel, "any positive grant reaches the free level")
        assertEquals(1, change.levelsGained!!.first)
        assertEquals(1, change.levelsGained.last)
    }

    /**
     * Implementation notes:
     * - `val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0), 0, null...`: The free level must not be re-consumable, or it is an infinite loop by another name.
     */
    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @DisplayName("free first level is applied only once")
    fun `free first level applied only`() {
        val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0), 0, null, true)
        val change = LevelProgression.progress(curve, currentLevel = 0, currentXp = 0.0, amount = 150.0)

        assertEquals(2, change.newLevel, "free level, then one paid level")
        assertEquals(50.0, change.newXp)
    }

    /**
     * Implementation notes:
     * - `val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0), 0, null...`: The same policy as progressStopsAtMaxLevelAndBanksTheRemainder, entered from the
     *   other side: already at max on entry rather than crossing into it. Both must agree.
     */
    @Test
    fun maxLevelXpIsBankedByDefault() {
        val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0), 0, null, false)
        val banked = LevelProgression.progress(curve, currentLevel = 1, currentXp = 0.0, amount = 500.0)

        assertEquals(500.0, banked.newXp)
        assertEquals(0.0, LevelProgression.progress(curve, currentLevel = 1, currentXp = 0.0, amount = 500.0, clearXpAtMaxLevel = true).newXp)
    }

    /**
     * Implementation notes:
     * - `assertEquals(1.0, LevelProgression.progressFraction(0.0, 0.0, false))`: Regression: %percentage_progress% used to render "Infinity%" and "NaN%".
     */
    @Test
    fun progressFractionIsAlwaysFinite() {
        assertEquals(1.0, LevelProgression.progressFraction(0.0, 0.0, false))
        assertEquals(1.0, LevelProgression.progressFraction(currentXp = 5.0, required = Double.POSITIVE_INFINITY, atMaxLevel = true))
        assertEquals(1.0, LevelProgression.progressFraction(currentXp = 0.0, required = Double.NaN, atMaxLevel = false))
        assertEquals(0.5, LevelProgression.progressFraction(currentXp = 50.0, required = 100.0, atMaxLevel = false))
        assertEquals(
            1.0,
            LevelProgression.progressFraction(currentXp = 500.0, required = 100.0, atMaxLevel = false),
            "clamped, never above 1"
        )
        assertEquals(
            0.0,
            LevelProgression.progressFraction(currentXp = -5.0, required = 100.0, atMaxLevel = false),
            "clamped, never below 0"
        )
    }

    @Test
    @DisplayName("progress fraction is one at max level")
    fun `progress fraction one at max`() {
        assertEquals(1.0, LevelProgression.progressFraction(currentXp = 0.0, required = 100.0, atMaxLevel = true))
    }
}
