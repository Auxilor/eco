package com.willfp.eco.core.bossbar;

import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.jetbrains.annotations.NotNull;

/**
 * A boss bar shown to a player for a limited time.
 *
 * @param title          The title, already formatted.
 * @param progress       The progress, between 0 and 1. Values outside are clamped.
 * @param color          The color.
 * @param style          The style.
 * @param durationMillis How long the bar shows for after the last update, in milliseconds.
 */
public record TemporaryBossBar(@NotNull String title,
                               double progress,
                               @NotNull BarColor color,
                               @NotNull BarStyle style,
                               long durationMillis) {
}
