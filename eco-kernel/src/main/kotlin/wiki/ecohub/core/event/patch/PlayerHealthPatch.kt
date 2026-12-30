package wiki.ecohub.core.event.patch

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.core.Eco
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.game.entity.player.saveHealth
import wiki.ecohub.game.entity.player.savedHealth
import kotlin.math.max
import kotlin.math.min
import wiki.ecohub.util.attempt

private const val DEFAULT_FIX_DURATION = 3
private const val DEFAULT_MAX_HEALTH = 20.0

/**
 * Keeps player health across quit and join when max health comes from attributes added after join.
 *
 * Enabled by `enable-health-fix`; reads `health-fix-duration` and `health-fix-interval` from config.yml.
 */
object PlayerHealthPatch: Listener {
    /**
     * Save the player's health on quit.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun handlePlayerQuit(event: PlayerQuitEvent) {
        event.player.saveHealth()
    }

    /**
     * Implementation notes:
     * - `timesToRun`: ceil fix for int
     * - `plugin.scheduler.onEntity(event.player).runTimer`: Run every tick for up to user defined duration in config.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun handlePlayerJoin(event: PlayerJoinEvent) {
        val plugin = Eco.get().getEcoPlugin()

        if (!plugin.configYml.getBool("enable-health-fix")) {
            return
        }

        val duration = plugin.configYml.getInt("health-fix-duration", 3).takeIf { it > 0 } ?: DEFAULT_FIX_DURATION
        val interval = plugin.configYml.getInt("health-fix-interval", 1).coerceIn(minimumValue = 1, maximumValue = duration)
        val monitor = HealthMonitor(event.player, timesToRun = (duration + interval - 1) / interval)

        plugin.scheduler.onEntity(event.player).runTimer(runnable = { task ->
            if (!monitor.tick()) {
                task.cancel()
            }
        }, delay = 1L, repeat = interval * 20L)
    }

    /**
     * Implementation notes:
     * - `val percent = currentHealth / previousMax`: Otherwise, preserve the same percentage of health.
     */
    fun getNewHealth(currentHealth : Double,
                     savedHealth : Double,
                     currentMax : Double,
                     previousMax : Double
                    ): Double {

        if (previousMax <= 0.0) {
            return min(a = savedHealth, b = currentMax)
        }

        if (currentHealth >= previousMax) {
            return min(a = max(a = savedHealth, b = currentHealth), b = currentMax)
        } else {
            val percent = currentHealth / previousMax
            return min(a = currentMax * percent, b = currentMax)
        }
    }
}

private class HealthMonitor(private val player: Player, private var timesToRun: Int) {
    private var previousMax = player.currentMaxHealth

    fun tick(): Boolean {
        if (timesToRun <= 0) {
            return false
        }

        timesToRun--

        if (player.isOnline && !player.isDead) {
            attempt { restoreHealth() }.onFailure { e ->
                Eco.get().getEcoPlugin().logger.warning("Exception while monitoring health attribute: ${e.message.orEmpty()}")
            }
        }

        return true
    }

    private fun restoreHealth() {
        val currentMax = player.currentMaxHealth

        if (currentMax != previousMax) {
            player.health = PlayerHealthPatch.getNewHealth(
                currentHealth = player.health,
                savedHealth = player.savedHealth,
                currentMax = currentMax,
                previousMax = previousMax
            )
            previousMax = currentMax
        }
    }
}

private val Player.currentMaxHealth: Double
    get() = getAttributeValue("minecraft:max_health") ?: DEFAULT_MAX_HEALTH
