package wiki.ecohub.data.profile

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerPreLoginEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerLoginEvent
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils

private const val REFRESH_DELAY_TICKS = 5L

/**
 * Migrates, unloads and refreshes profiles as players connect and leave.
 *
 * @param plugin The plugin.
 * @param handler The profile handler.
 */
class ProfileLoadListener(
    private val plugin: EcoPlugin,
    private val handler: ProfileHandler
) : Listener {
    /**
     * Carry a joining player's profile out of data.yml, if a migration is still running.
     *
     * This event is off the main thread and fires before anything can read the profile, so the one
     * blocking copy a player costs happens while they are still connecting.
     */
    @EventHandler
    fun onPreLogin(event: AsyncPlayerPreLoginEvent) {
        handler.ensureMigrated(event.uniqueId)
    }

    /**
     * Drop any stale cached profile before the player logs in.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun onLogin(event: PlayerLoginEvent) {
        handler.unloadPlayer(event.player.uniqueId)
    }

    /**
     * Unload the player's profile when they leave.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onLeave(event: PlayerQuitEvent) {
        handler.unloadPlayer(event.player.uniqueId)
    }

    /**
     * Update the player's saved display name shortly after they join.
     *
     * @param event The event.
     */
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        plugin.scheduler.onEntity(event.player).runLater(REFRESH_DELAY_TICKS) {
            PlayerUtils.updateSavedDisplayName(event.player)
        }
    }
}
