package wiki.ecohub.modules.progression.curve

/**
 * Pure XP-to-level arithmetic.
 *
 * ## Termination
 *
 * The loop below stops on any of three independent conditions, so it terminates even if the
 * other two are useless:
 *
 * 1. `level >= curve.maxLevel` - the product cap.
 * 2. `required` is not finite or not positive - the misconfiguration guard.
 * 3. `xp < required` - the ordinary case.
 *
 * Condition 2 is what makes this safe. Every StackOverflowError and server hang this replaced
 * came from a `<= 0` requirement making condition 3 permanently false while condition 1 was
 * effectively absent - an unset maximum, one left at `Int.MAX_VALUE`, or an XP path that
 * checked no cap at all. Do not remove condition 2 on the grounds that the curve "should" be
 * validated at load: a formula is evaluated per level, so a curve that is fine at level 1 can
 * be broken at level 400.
 */
object LevelProgression {
    /**
     * Apply an XP grant.
     *
     * Implementation notes:
     * - `if (curve.freeLevel == level + 1 && level < curve.maxLevel)`: The free level, applied exactly once and outside the loop below. Inside the loop a
     *   zero cost would either trip the termination guard or, if that guard were relaxed
     *   for it, reintroduce the unbounded loop. Once, here, is safe.
     * - `if (clearXpAtMaxLevel)`: Whether leftover XP is banked or discarded at max level is the caller's policy,
     *   expressed once through clearXpAtMaxLevel. Callers disagree on it, so this
     *   preserves whichever they already did rather than choosing for them.
     * - `return LevelChange(currentLevel, xp, null, reason)`: No level gained: bank the total, including on a broken curve. Discarding the
     *   grant instead would destroy the player's XP for the duration of a server
     *   owner's config mistake, and silently - they would see XP go in and nothing come
     *   out. Banking it means the progress is still there once the curve is fixed, and
     *   it is the same policy the max-level branch above applies for the same reason.
     *
     * @param curve        The level curve.
     * @param currentLevel The player's current level.
     * @param currentXp    XP already banked toward the next level.
     * @param amount       XP to add. Non-positive and non-finite amounts are no-ops; reject
     *                     them at your entry point if you want to tell the caller why.
     * @param clearXpAtMaxLevel Whether to discard leftover XP on reaching max level. Pass
     *                     `false` to keep banking it. Defaulted to `false` so that a caller
     *                     who does not think about it keeps the progress rather than silently
     *                     discarding it. It is applied uniformly, whether max level was
     *                     crossed into by this grant or already held before it - there is one
     *                     policy, and this is it.
     * @return The change to apply.
     */
    @JvmStatic
    @JvmOverloads
    fun progress(
        curve: LevelCurve,
        currentLevel: Int,
        currentXp: Double,
        amount: Double,
        clearXpAtMaxLevel: Boolean = false
    ): LevelChange {
        val startingXp = if (currentXp.isFinite() && currentXp > 0.0) currentXp else 0.0

        if (!amount.isFinite() || amount <= 0.0) {
            return LevelChange(currentLevel, startingXp, null, StopReason.NOT_ENOUGH_XP)
        }

        if (currentLevel >= curve.maxLevel) {
            val banked = if (clearXpAtMaxLevel) 0.0 else startingXp + amount
            return LevelChange(currentLevel, banked, null, StopReason.MAX_LEVEL)
        }

        var level = currentLevel
        var xp = startingXp + amount

        if (curve.freeLevel == level + 1) {
            level++
        }

        var required = curve.requirementAfter(level)

        while (required != null && xp >= required) {
            xp -= required
            level++
            required = curve.requirementAfter(level)
        }

        return settle(curve, currentLevel, level, xp, required, clearXpAtMaxLevel)
    }

    private fun settle(
        curve: LevelCurve,
        currentLevel: Int,
        level: Int,
        xp: Double,
        required: Double?,
        clearXpAtMaxLevel: Boolean
    ): LevelChange {
        val isMaxLevel = level >= curve.maxLevel
        val reason = when {
            isMaxLevel -> StopReason.MAX_LEVEL
            required == null -> StopReason.INVALID_REQUIREMENT
            else -> StopReason.NOT_ENOUGH_XP
        }
        val levelsGained = if (level == currentLevel) null else currentLevel + 1..level

        return LevelChange(level, if (isMaxLevel && clearXpAtMaxLevel) 0.0 else xp, levelsGained, reason)
    }

    /**
     * A progress fraction safe to render.
     *
     * Returns a value in `0.0..1.0`, never `NaN` and never infinite. A zero or unusable
     * requirement reads as complete rather than as a division by zero, and max level always
     * reads as complete rather than as 0% forever.
     *
     * @param currentXp   XP banked toward the next level.
     * @param required    XP required for the next level.
     * @param atMaxLevel  Whether the holder is at the maximum level.
     * @return The fraction, in 0.0..1.0.
     */
    @JvmStatic
    fun progressFraction(currentXp: Double, required: Double, atMaxLevel: Boolean): Double {
        if (atMaxLevel) {
            return 1.0
        }

        if (!required.isFinite() || required <= 0.0) {
            return 1.0
        }

        if (!currentXp.isFinite()) {
            return 0.0
        }

        return (currentXp / required).coerceIn(minimumValue = 0.0, maximumValue = 1.0)
    }

    /**
     * The level reached by a cumulative total, for threshold ladders rather than XP banks.
     *
     * Used where progression is "you have mined 5,000 blocks, that is tier 4" rather than
     * "you have 40 XP toward the next level". Thresholds must be strictly increasing; a
     * non-increasing entry ends the ladder there rather than producing a tier that can be
     * skipped past.
     *
     * @param thresholds The cumulative total required for tier 1, 2, 3...
     * @param total      The cumulative total held.
     * @return The tier reached, 0 if below the first threshold.
     */
    @JvmStatic
    fun levelForCumulative(thresholds: List<Double>, total: Double): Int {
        if (!total.isFinite() || total <= 0.0) {
            return 0
        }

        var previous = Double.NEGATIVE_INFINITY

        return thresholds.takeWhile { threshold ->
            val isReached = threshold.isFinite() && threshold > previous && total >= threshold
            previous = threshold
            isReached
        }.size
    }

    /** The usable XP requirement of the level after [level], or null at max level or if it is invalid. */
    private fun LevelCurve.requirementAfter(level: Int): Double? =
        if (level >= maxLevel) null else xpToReach(level + 1).takeIf { it.isFinite() && it > 0.0 }
}
