package com.willfp.eco.core.experience;

import com.willfp.eco.core.Eco;
import com.willfp.eco.core.EcoPlugin;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Class to manage overrides of the vanilla experience bar.
 * <p>
 * Overrides are display only: a player's real experience and levels never change. When several
 * bars are active for the same player, the one with the highest priority shows, ties going to the
 * bar registered first. With no active bar, the player sees their real experience.
 * <p>
 * Real experience also shows while an enchanting table or anvil is open, because the client uses
 * the level it displays to decide what the player can afford.
 */
public final class ExperienceBars {
    /**
     * Register an experience bar.
     * <p>
     * The bar is registered under {@code plugin:id}, so registering the same ID for the same
     * plugin again replaces the existing bar rather than adding a second one. Every bar a plugin
     * owns is unregistered when the plugin is disabled.
     *
     * @param plugin   The plugin that owns the bar.
     * @param id       The ID of the bar, unique within the plugin.
     * @param priority The priority. Higher priorities show over lower ones.
     * @param provider The provider of the bar.
     * @return The bar.
     */
    @NotNull
    public static ExperienceBar register(@NotNull final EcoPlugin plugin,
                                         @NotNull final String id,
                                         final int priority,
                                         @NotNull final ExperienceBarProvider provider) {
        return Eco.get().registerExperienceBar(plugin, id, priority, provider);
    }

    /**
     * Render a player's experience bar now, rather than at the next interval.
     * <p>
     * Call this from the player's own thread.
     *
     * @param player The player.
     */
    public static void refresh(@NotNull final Player player) {
        Eco.get().refreshExperienceBar(player);
    }

    private ExperienceBars() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
