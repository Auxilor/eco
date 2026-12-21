package com.willfp.eco.core.experience;

/**
 * What the vanilla experience bar shows.
 *
 * @param progress How full the bar is. Limited to between 0 and 1, and 0 if not finite.
 * @param level    The number above the bar, at least 0.
 */
public record ExperienceBarDisplay(float progress,
                                   int level) {
    /**
     * Create a new display.
     *
     * @param progress How full the bar is. Limited to between 0 and 1, and 0 if not finite.
     * @param level    The number above the bar, at least 0.
     */
    public ExperienceBarDisplay {
        progress = Float.isFinite(progress) ? Math.clamp(progress, 0F, 1F) : 0F;
        level = Math.max(level, 0);
    }
}
