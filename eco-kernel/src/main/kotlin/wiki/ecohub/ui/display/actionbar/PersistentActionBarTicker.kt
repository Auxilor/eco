package wiki.ecohub.ui.display.actionbar

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Ticks each online player's persistent action bar on the player's own thread.
 */
class PersistentActionBarTicker(
    private val plugin: EcoPlugin,
    private val service: PersistentActionBarService
) : Listener {
    private val tasks = ConcurrentHashMap<UUID, EcoTask>()

    /**
     * Start ticking every online player.
     */
    fun startAll() {
        for (player in Bukkit.getServer().onlinePlayers) {
            start(player)
        }
    }

    private fun start(player: Player) {
        tasks.put(
            player.uniqueId,
            plugin.scheduler.onEntity(player).runTimer(
                PersistentActionBarService.TICK_INTERVAL,
                PersistentActionBarService.TICK_INTERVAL
            ) { service.tick(player) }
        )?.cancel()
    }

    /**
     * Start ticking a player who joined.
     *
     * @param event The event.
     */
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        start(event.player)
    }

    /**
     * Stop ticking a player who quit, and forget their state.
     *
     * @param event The event.
     */
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        tasks.remove(event.player.uniqueId)?.cancel()
        service.remove(event.player)
    }
}
