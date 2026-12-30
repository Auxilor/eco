package wiki.ecohub.ui.display.experiencebar

import org.bukkit.entity.Player
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Class to manage overrides of the vanilla experience bar.
 *
 * Overrides are display only: a player's real experience and levels never change. When several
 * bars are active for the same player, the one with the highest priority shows, ties going to the
 * bar registered first. With no active bar, the player sees their real experience.
 *
 * Real experience also shows while an enchanting table or anvil is open, because the client uses
 * the level it displays to decide what the player can afford.
 */
object ExperienceBars {
    /**
     * Register an experience bar.
     *
     * The bar is registered under `plugin:id`, so registering the same ID for the same plugin
     * again replaces the existing bar rather than adding a second one. Every bar a plugin owns is
     * unregistered when the plugin is disabled.
     *
     * @param plugin   The plugin that owns the bar.
     * @param id       The ID of the bar, unique within the plugin.
     * @param priority The priority. Higher priorities show over lower ones.
     * @param provider The provider of the bar.
     * @return The bar.
     */
    @JvmStatic
    fun register(
        plugin: EcoPlugin,
        id: String,
        priority: Int,
        provider: ExperienceBarProvider
    ): ExperienceBar = Eco.get().registerExperienceBar(plugin, id, priority, provider)

    /**
     * Render a player's experience bar now, rather than at the next interval.
     *
     * Call this from the player's own thread.
     *
     * @param player The player.
     */
    @JvmStatic
    fun refresh(player: Player) {
        Eco.get().refreshExperienceBar(player)
    }
}
