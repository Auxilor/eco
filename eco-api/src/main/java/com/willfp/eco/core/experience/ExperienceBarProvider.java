package com.willfp.eco.core.experience;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Decides what the vanilla experience bar shows for a player.
 * <p>
 * Called on the player's own thread every few ticks, so it should be cheap.
 */
@FunctionalInterface
public interface ExperienceBarProvider {
    /**
     * Render the experience bar for a player.
     *
     * @param player The player.
     * @return The display, or null if the bar is not active for the player.
     */
    @Nullable
    ExperienceBarDisplay render(@NotNull Player player);
}
