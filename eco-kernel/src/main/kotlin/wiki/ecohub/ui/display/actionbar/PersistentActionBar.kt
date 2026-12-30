package wiki.ecohub.ui.display.actionbar

import org.bukkit.NamespacedKey
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * A registered persistent action bar.
 */
interface PersistentActionBar {
    /**
     * Get the key of the bar, as `plugin:id`.
     *
     * @return The key.
     */
    fun getKey(): NamespacedKey

    /**
     * Get the plugin that owns the bar.
     *
     * @return The plugin.
     */
    fun getPlugin(): EcoPlugin

    /**
     * Get the priority of the bar. Higher priorities show over lower ones.
     *
     * @return The priority.
     */
    fun getPriority(): Int

    /**
     * Unregister the bar.
     */
    fun unregister()
}
