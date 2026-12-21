package com.willfp.eco.core.experience;

import com.willfp.eco.core.EcoPlugin;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

/**
 * A registered experience bar.
 */
public interface ExperienceBar {
    /**
     * Get the key of the bar, as {@code plugin:id}.
     *
     * @return The key.
     */
    @NotNull
    NamespacedKey getKey();

    /**
     * Get the plugin that owns the bar.
     *
     * @return The plugin.
     */
    @NotNull
    EcoPlugin getPlugin();

    /**
     * Get the priority of the bar. Higher priorities show over lower ones.
     *
     * @return The priority.
     */
    int getPriority();

    /**
     * Unregister the bar.
     */
    void unregister();
}
