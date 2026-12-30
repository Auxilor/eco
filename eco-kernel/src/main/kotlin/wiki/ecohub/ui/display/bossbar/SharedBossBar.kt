package wiki.ecohub.ui.display.bossbar

import net.kyori.adventure.bossbar.BossBar
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * A boss bar shown to a changing set of players, such as everyone online or everyone near a
 * mob. Change [bar] to update it for every viewer at once.
 *
 * Works on Spigot, Paper and Folia: viewers are shown and hidden on the thread that owns them,
 * whichever thread [showTo] is called from.
 *
 * @param plugin The plugin showing it.
 * @property bar The boss bar.
 */
class SharedBossBar(
    private val plugin: EcoPlugin,
    val bar: BossBar
) {
    private val viewers = ConcurrentHashMap<UUID, Player>()

    /**
     * Show the bar to exactly [players]: those new to it see it, and those no longer among them,
     * or no longer online, stop seeing it.
     *
     * @param players The players to show it to.
     */
    fun showTo(players: Collection<Player>) {
        val wanted = players.associateBy { it.uniqueId }

        for ((uuid, player) in viewers) {
            if (uuid !in wanted || !player.isOnline) {
                viewers.remove(uuid)
                hide(player)
            }
        }

        for ((uuid, player) in wanted) {
            if (viewers.putIfAbsent(uuid, player) == null) {
                player.setBossBarShown(bar, shown = true, plugin = plugin)
            }
        }
    }

    /**
     * Stop showing the bar to anyone.
     */
    fun hideAll() {
        for (player in viewers.values) {
            hide(player)
        }

        viewers.clear()
    }

    private fun hide(player: Player) {
        if (player.isOnline) {
            player.setBossBarShown(bar, shown = false, plugin = plugin)
        }
    }
}
