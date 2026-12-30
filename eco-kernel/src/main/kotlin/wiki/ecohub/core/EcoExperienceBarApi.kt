package wiki.ecohub.core

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.experiencebar.ExperienceBar
import wiki.ecohub.ui.display.experiencebar.ExperienceBarProvider

/**
 * The experience bar parts of [Eco].
 */
interface EcoExperienceBarApi {
    /**
     * Register an experience bar.
     *
     * @param plugin   The plugin that owns the bar.
     * @param id       The ID of the bar, unique within the plugin.
     * @param priority The priority. Higher priorities show over lower ones.
     * @param provider The provider of the bar.
     * @return The bar.
     */
    fun registerExperienceBar(
        plugin: EcoPlugin,
        id: String,
        priority: Int,
        provider: ExperienceBarProvider
    ): ExperienceBar

    /**
     * Render a player's experience bar now. Call this from the player's own thread.
     *
     * @param player The player.
     */
    fun refreshExperienceBar(player: Player)
}
