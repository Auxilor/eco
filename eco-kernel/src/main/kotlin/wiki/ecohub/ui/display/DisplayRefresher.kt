package wiki.ecohub.ui.display

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.atomic.AtomicBoolean

private const val MIN_RECOMMENDED_INTERVAL = 20L

private const val REFRESH_SPREAD_TICKS = 20

/**
 * Sends players their inventories again, so item display is rebuilt.
 *
 * @param plugin The plugin.
 * @param clearDisplayFrame Clears the cached display frame of a player before the resend.
 */
class DisplayRefresher(
    private val plugin: EcoPlugin,
    private val clearDisplayFrame: (Player) -> Unit
) {
    private val pending = AtomicBoolean(false)

    /**
     * Refresh every player on the next tick, if `display-refresh-on-reload` is enabled.
     *
     * Several requests in the same tick only refresh once.
     */
    fun request() {
        if (!plugin.isEnabled || !plugin.configYml.getBool("display-refresh-on-reload")) {
            return
        }

        pending.set(true)

        plugin.scheduler.global().runLater(1) {
            if (pending.compareAndSet(true, false)) {
                refresh()
            }
        }
    }

    /**
     * Invalidate the display cache and resend every online player's inventory.
     *
     * Resends are spread over 20 ticks.
     */
    fun refresh() {
        Display.invalidate()

        Bukkit.getServer().onlinePlayers.forEachIndexed { index, player ->
            plugin.scheduler.onEntity(player).runLater(1L + index % REFRESH_SPREAD_TICKS) { resend(player) }
        }
    }

    /**
     * Start resending every player's inventory once per interval.
     *
     * Players are spread across the interval by UUID. A warning is logged for intervals under 20 ticks.
     *
     * @param interval The interval, in ticks.
     */
    fun startPeriodicRefresh(interval: Long) {
        if (interval < MIN_RECOMMENDED_INTERVAL) {
            plugin.logger.warning(
                "display-refresh-interval is $interval ticks. Every player's inventory is sent again once per " +
                        "interval, so intervals under $MIN_RECOMMENDED_INTERVAL ticks can cost a lot of performance."
            )
        }

        var tick = 0L

        plugin.scheduler.global().runTimer(1L, 1L) {
            val bucket = tick++ % interval

            for (player in Bukkit.getServer().onlinePlayers) {
                if (Math.floorMod(player.uniqueId.hashCode().toLong(), interval) == bucket) {
                    plugin.scheduler.onEntity(player).run { resend(player) }
                }
            }
        }
    }

    private fun resend(player: Player) {
        if (!player.isOnline) {
            return
        }

        clearDisplayFrame(player)
        player.updateInventory()
    }
}
