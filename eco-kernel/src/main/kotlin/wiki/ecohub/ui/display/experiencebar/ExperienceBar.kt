package wiki.ecohub.ui.display.experiencebar

import org.bukkit.NamespacedKey
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * A registered experience bar.
 */
interface ExperienceBar {
    /**
     * The key of the bar, as `plugin:id`.
     */
    val key: NamespacedKey

    /**
     * The plugin that owns the bar.
     */
    val plugin: EcoPlugin

    /**
     * The priority of the bar. Higher priorities show over lower ones.
     */
    val priority: Int

    /**
     * Unregister the bar.
     */
    fun unregister()
}
