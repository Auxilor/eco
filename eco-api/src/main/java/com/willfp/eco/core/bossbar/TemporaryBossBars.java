package com.willfp.eco.core.bossbar;

import com.willfp.eco.core.Eco;
import com.willfp.eco.core.EcoPlugin;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Class to show temporary boss bars.
 * <p>
 * Each bar is keyed by its plugin, player and ID. Showing a bar with the same key again updates
 * the bar the player already sees and restarts its timer, rather than adding a second bar. Every
 * bar a plugin owns is removed when the plugin is disabled.
 */
public final class TemporaryBossBars {
    /**
     * Show a temporary boss bar to a player.
     *
     * @param plugin The plugin that owns the bar.
     * @param player The player.
     * @param id     The ID of the bar, unique per player within the plugin.
     * @param bar    The bar.
     */
    public static void show(@NotNull final EcoPlugin plugin,
                            @NotNull final Player player,
                            @NotNull final String id,
                            @NotNull final TemporaryBossBar bar) {
        Eco.get().showTemporaryBossBar(plugin, player, id, bar);
    }

    private TemporaryBossBars() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
