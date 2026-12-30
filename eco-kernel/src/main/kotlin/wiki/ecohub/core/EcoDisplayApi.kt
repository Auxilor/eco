package wiki.ecohub.core

import net.kyori.adventure.platform.bukkit.BukkitAudiences
import net.kyori.adventure.text.Component
import org.bukkit.Location
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.DisplayRecorder
import wiki.ecohub.ui.display.actionbar.ActionBarProvider
import wiki.ecohub.ui.display.actionbar.PersistentActionBar
import java.util.UUID

/**
 * Shows text and markers to players.
 */
interface EcoDisplayApi {
    /**
     * Get the display recorder.
     *
     * @return The recorder.
     */
    fun getDisplayRecorder(): DisplayRecorder

    /**
     * Send displayed items to players again, after a reload.
     */
    fun requestDisplayRefresh()

    /**
     * Get Adventure audiences.
     *
     * @return The audiences.
     */
    fun getAdventure(): BukkitAudiences?

    /**
     * Register a persistent action bar.
     *
     * @param plugin   The plugin that owns the bar.
     * @param id       The ID of the bar, unique within the plugin.
     * @param priority The priority. Higher priorities show over lower ones.
     * @param provider The provider of the bar.
     * @return The bar.
     */
    fun registerPersistentActionBar(
        plugin: EcoPlugin,
        id: String,
        priority: Int,
        provider: ActionBarProvider
    ): PersistentActionBar

    /**
     * Render and send a player's persistent action bar on the next tick, even if unchanged.
     *
     * @param player The player.
     */
    fun refreshPersistentActionBar(player: Player)

    /**
     * Format a string with MiniMessage.
     *
     * @param message The message.
     * @return The formatted string.
     */
    fun formatMiniMessage(message: String): String

    /**
     * Show a waypoint to a player on their locator bar.
     *
     * @param viewer   The player to show it to.
     * @param id       The waypoint ID, used later to hide it.
     * @param location The waypoint location.
     * @param color    The packed RGB colour, or null for the default style colour.
     */
    fun showWaypoint(
        viewer: Player,
        id: UUID,
        location: Location,
        color: Int?
    )

    /**
     * Hide a waypoint previously shown to a player.
     *
     * @param viewer The player.
     * @param id     The waypoint ID.
     */
    fun hideWaypoint(viewer: Player, id: UUID)

    /**
     * Set a client-side entity display name.
     *
     * @param entity  The entity.
     * @param player  The player.
     * @param name    The display name.
     * @param visible If the display name should be forcibly visible.
     */
    fun setClientsideDisplayName(
        entity: LivingEntity,
        player: Player,
        name: Component,
        visible: Boolean
    )
}
