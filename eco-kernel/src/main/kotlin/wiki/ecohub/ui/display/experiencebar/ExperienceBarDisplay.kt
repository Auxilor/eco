package wiki.ecohub.ui.display.experiencebar

/**
 * What the vanilla experience bar shows.
 *
 * @property progress How full the bar is, between 0 and 1.
 * @property level    The number above the bar, at least 0.
 */
@ConsistentCopyVisibility
data class ExperienceBarDisplay private constructor(
    val progress: Float,
    val level: Int
) {
    /**
     * Static members of [ExperienceBarDisplay].
     */
    companion object {
        /**
         * Create a new display.
         *
         * @param progress How full the bar is. Limited to between 0 and 1, and 0 if not finite.
         * @param level    The number above the bar. At least 0.
         * @return The display.
         */
        @JvmStatic
        fun create(progress: Float, level: Int): ExperienceBarDisplay = ExperienceBarDisplay(
            progress = progress.takeIf { it.isFinite() }?.coerceIn(minimumValue = 0f, maximumValue = 1f) ?: 0f,
            level = level.coerceAtLeast(0)
        )
    }
}
