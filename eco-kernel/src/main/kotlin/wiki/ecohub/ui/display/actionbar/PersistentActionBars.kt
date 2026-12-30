package wiki.ecohub.ui.display.actionbar

import org.bukkit.entity.Player
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Class to manage persistent action bars.
 *
 * A persistent action bar is shown to a player for as long as its provider renders one. When
 * several bars are active for the same player, the one with the highest priority shows, ties
 * going to the bar registered first.
 *
 * Any other action bar message, from any plugin, pauses persistent bars for that player for a
 * few seconds, so one-off messages are never overwritten.
 */
object PersistentActionBars {
    /**
     * Register a persistent action bar.
     *
     * The bar is registered under `plugin:id`, so registering the same ID for the same
     * plugin again replaces the existing bar rather than adding a second one. Every bar a plugin
     * owns is unregistered when the plugin is disabled.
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
        provider: ActionBarProvider
    ): PersistentActionBar = Eco.get().registerPersistentActionBar(plugin, id, priority, provider)

    /**
     * Render and send a player's persistent action bar on the next tick, even if it has not
     * changed.
     *
     * @param player The player.
     */
    @JvmStatic
    fun refresh(player: Player) {
        Eco.get().refreshPersistentActionBar(player)
    }
}
