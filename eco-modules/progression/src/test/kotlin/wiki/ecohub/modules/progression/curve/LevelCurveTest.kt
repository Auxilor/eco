package wiki.ecohub.modules.progression.curve

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class LevelCurveTest {
    /**
     * Implementation notes:
     * - `val curve: LevelCurve = LevelCurve.Requirements(listOf(10.0, 20.0, 30....`: requirements[0] is the cost of reaching level 2, since players start at level 1.
     */
    @Test
    @DisplayName("requirements curve costs the listed amount")
    fun `requirements curve costs`() {
        val curve: LevelCurve = LevelCurve.Requirements(listOf(10.0, 20.0, 30.0), 1, null, false)

        assertEquals(10.0, curve.xpToReach(2))
        assertEquals(20.0, curve.xpToReach(3))
        assertEquals(30.0, curve.xpToReach(4))
    }

    /**
     * Implementation notes:
     * - `val curve: LevelCurve = LevelCurve.Requirements(listOf(10.0), 1, null,...`: Without freeFirstLevel there is no zero-cost level; the start level itself and
     *   anything below it can never be "reached", so pricing them yields infinity rather
     *   than an index error or a free promotion.
     */
    @Test
    @DisplayName("levels at or below the start level are unreachable")
    fun `levels at or below start level`() {
        val curve: LevelCurve = LevelCurve.Requirements(listOf(10.0), 1, null, false)

        assertEquals(Double.POSITIVE_INFINITY, curve.xpToReach(1))
        assertEquals(Double.POSITIVE_INFINITY, curve.xpToReach(0))
        assertEquals(Double.POSITIVE_INFINITY, curve.xpToReach(-5))
    }

    /**
     * Implementation notes:
     * - `val fromZero: LevelCurve = LevelCurve.Requirements(listOf(10.0, 20.0),...`: EcoSkills starts at 0, EcoMinions at 1, and the same config list must price
     *   differently for each. Getting this wrong reprices every level on every server.
     */
    @Test
    fun startLevelShiftsTheWholeCurve() {
        val fromZero: LevelCurve = LevelCurve.Requirements(listOf(10.0, 20.0), 0, null, false)
        val fromOne: LevelCurve = LevelCurve.Requirements(listOf(10.0, 20.0), 1, null, false)

        assertEquals(10.0, fromZero.xpToReach(1))
        assertEquals(20.0, fromZero.xpToReach(2))

        assertEquals(Double.POSITIVE_INFINITY, fromOne.xpToReach(1))
        assertEquals(10.0, fromOne.xpToReach(2))
    }

    /**
     * Implementation notes:
     * - `val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0, 200.0), ...`: EcoJobs/EcoPets: joinJob leaves the player at level 0 and the 0 -> 1 transition is
     *   free. It is exposed as freeLevel and handled once by the progression loop; pricing
     *   it through xpToReach must still return infinity so progress bars never divide by it.
     */
    @Test
    @DisplayName("free first level is exposed and not priced as zero")
    fun `free first level exposed not`() {
        val curve: LevelCurve = LevelCurve.Requirements(listOf(100.0, 200.0), 0, null, true)

        assertEquals(1, curve.freeLevel)
        assertEquals(Double.POSITIVE_INFINITY, curve.xpToReach(1))
        assertEquals(100.0, curve.xpToReach(2))
        assertEquals(200.0, curve.xpToReach(3))
    }

    /**
     * Implementation notes:
     * - `val curve: LevelCurve = LevelCurve.Requirements(listOf(10.0, 20.0), 1,...`: Regression: indexing past the list used to throw IndexOutOfBoundsException mid-gain.
     */
    @Test
    @DisplayName("requirements curve returns infinity past end")
    fun `requirements curve returns`() {
        val curve: LevelCurve = LevelCurve.Requirements(listOf(10.0, 20.0), 1, null, false)

        assertEquals(Double.POSITIVE_INFINITY, curve.xpToReach(4))
        assertEquals(Double.POSITIVE_INFINITY, curve.xpToReach(1_000_000))
    }

    @Test
    @DisplayName("requirements curve derives max level from the list")
    fun `requirements curve derives max`() {
        assertEquals(4, LevelCurve.Requirements(listOf(10.0, 20.0, 30.0), 1, null, false).maxLevel)
        assertEquals(2, LevelCurve.Requirements(requirements = listOf(10.0, 20.0, 30.0), startLevel = 1, configuredMaxLevel = 2, freeFirstLevel = false).maxLevel)
    }

    @Test
    fun formulaCurveEvaluatesPerLevel() {
        val curve: LevelCurve = LevelCurve.Formula("x", 1, null) { _, level -> level * 100.0 }

        assertEquals(200.0, curve.xpToReach(2))
        assertEquals(500.0, curve.xpToReach(5))
    }

    /**
     * Implementation notes:
     * - `assertEquals`: The whole recursion-bomb family starts here: a formula that yields <= 0 makes the
     *   level-up condition permanently true. Infinity makes it permanently false instead.
     */
    @Test
    @DisplayName("formula curve clamps non positive to infinity")
    fun `formula curve clamps non`() {
        assertEquals(
            Double.POSITIVE_INFINITY,
            LevelCurve.Formula("x", 1, null) { _, _ -> 0.0 }.xpToReach(2)
        )
        assertEquals(
            Double.POSITIVE_INFINITY,
            LevelCurve.Formula("x", 1, null) { _, _ -> -50.0 }.xpToReach(2)
        )
    }

    @Test
    @DisplayName("formula curve clamps non finite to infinity")
    fun `formula clamps non finite`() {
        assertEquals(
            Double.POSITIVE_INFINITY,
            LevelCurve.Formula("x", 1, null) { _, _ -> Double.NaN }.xpToReach(2)
        )
        assertEquals(
            Double.POSITIVE_INFINITY,
            LevelCurve.Formula("x", 1, null) { _, _ -> Double.NEGATIVE_INFINITY }.xpToReach(2)
        )
    }

    /**
     * Implementation notes:
     * - `val curve: LevelCurve = LevelCurve.Formula("x", 1, null) { _, _ ->`: Expression evaluation runs on user config; a throw here used to reach the tick.
     */
    @Test
    @DisplayName("formula curve never propagates an evaluator throw")
    fun `formula curve never propagates`() {
        val curve: LevelCurve = LevelCurve.Formula("x", 1, null) { _, _ ->
            throw IllegalStateException("bad expression")
        }

        assertEquals(Double.POSITIVE_INFINITY, curve.xpToReach(2))
    }

    /**
     * Implementation notes:
     * - `val fromZero: LevelCurve = LevelCurve.Formula("x", 0, null) { _, l -> ...`: EcoBattlepass's tiers start at 0, so the 0 -> 1 tier must be priced, not treated as
     *   unreachable. A hardcoded `level < 2` guard here would freeze every pass at tier 0.
     */
    @Test
    @DisplayName("formula curve respects its start level")
    fun `formula curve respects start`() {
        val fromZero: LevelCurve = LevelCurve.Formula("x", 0, null) { _, l -> l * 100.0 }

        assertEquals(Double.POSITIVE_INFINITY, fromZero.xpToReach(0))
        assertEquals(100.0, fromZero.xpToReach(1))
        assertEquals(200.0, fromZero.xpToReach(2))
    }

    /**
     * Implementation notes:
     * - `assertEquals(Int.MAX_VALUE, LevelCurve.Formula("x", 1, null) { _, _ ->...`: EcoSkills relies on this default: with an xp-formula and no max-level, levelling is
     *   uncapped, and termination comes from the requirement guard in LevelProgression
     *   rather than from any ceiling. Covered here because EcoMinions' local curve test
     *   asserted it before that duplicate was deleted in Task 9.
     */
    @Test
    @DisplayName("formula curve without amax level is unbounded")
    fun `formula curve without amax`() {
        assertEquals(Int.MAX_VALUE, LevelCurve.Formula("x", 1, null) { _, _ -> 100.0 }.maxLevel)
        assertEquals(50, LevelCurve.Formula(expression = "x", startLevel = 1, configuredMaxLevel = 50) { _, _ -> 100.0 }.maxLevel)
    }

    @Test
    fun noneCurveNeverAdvances() {
        assertEquals(Double.POSITIVE_INFINITY, LevelCurve.None.xpToReach(2))
        assertEquals(1, LevelCurve.None.maxLevel)
    }

    /**
     * Implementation notes:
     * - `val parsed = LevelCurves.parse(formula = null, requirements = listOf(1...`: Regression: max-level larger than the list used to reach an unchecked index.
     */
    @Test
    @DisplayName("parse clamps max level to requirements size")
    fun `parse clamps max level`() {
        val parsed = LevelCurves.parse(formula = null, requirements = listOf(10.0, 20.0), maxLevel = 500, startLevel = 1, freeFirstLevel = false) { _, _ -> 0.0 }

        assertEquals(3, parsed.curve.maxLevel)
        assertEquals(1, parsed.problems.size)
        assertTrue(parsed.problems[0].message.contains("max-level"))
    }

    @Test
    fun parsePrefersFormulaAndSaysSo() {
        val parsed = LevelCurves.parse("100", listOf(10.0), null, 1, false) { _, _ -> 100.0 }

        assertInstanceOf(LevelCurve.Formula::class.java, parsed.curve)
        assertEquals(1, parsed.problems.size)
    }

    /**
     * Implementation notes:
     * - `val parsed = LevelCurves.parse(null, null, null, 1, false) { _, _ -> 0...`: Previously an IllegalStateException thrown from a hot path.
     */
    @Test
    @DisplayName("parse with neither key yields none and aproblem")
    fun `parse neither key yields none`() {
        val parsed = LevelCurves.parse(null, null, null, 1, false) { _, _ -> 0.0 }

        assertSame(LevelCurve.None, parsed.curve)
        assertEquals(1, parsed.problems.size)
    }

    /**
     * Implementation notes:
     * - `assertEquals(Double.POSITIVE_INFINITY, parsed.curve.xpToReach(3))`: The bad entry is unreachable rather than free.
     */
    @Test
    @DisplayName("parse rejects non positive requirement entries")
    fun `parse rejects non positive`() {
        val parsed = LevelCurves.parse(null, listOf(10.0, 0.0, 30.0), null, 1, false) { _, _ -> 0.0 }

        assertFalse(parsed.problems.isEmpty())
        assertEquals(Double.POSITIVE_INFINITY, parsed.curve.xpToReach(3))
    }

    /**
     * Implementation notes:
     * - `val skills = LevelCurves.parse(null, listOf(10.0, 0.0), null, 0, false...`: Hardcoding `index + 2` here is right only for a startLevel of 1 with no free level,
     *   and would misname the level in every EcoSkills, EcoJobs and EcoPets warning - which
     *   is worse than no warning, because it sends the owner to the wrong config line.
     */
    @Test
    @DisplayName("parse names the offending level in the callers own numbering")
    fun `parse names offending level`() {
        val skills = LevelCurves.parse(null, listOf(10.0, 0.0), null, 0, false) { _, _ -> 0.0 }
        assertTrue(skills.problems[0].message.contains("level 2"))

        val jobs = LevelCurves.parse(null, listOf(10.0, 0.0), null, 0, true) { _, _ -> 0.0 }
        assertTrue(jobs.problems[0].message.contains("level 3"))
    }
}
