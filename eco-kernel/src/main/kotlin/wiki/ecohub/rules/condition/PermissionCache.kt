package wiki.ecohub.rules.condition

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerChangedWorldEvent
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.core.plugin
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Permission results per player, kept only while LuckPerms reports permission changes. Read and
 * cleared from any thread.
 */
object PermissionCache : Listener {
    // Op status is the one change LuckPerms does not report.
    private class PlayerPermissions(
        val isOp: Boolean
    ) {
        val results = ConcurrentHashMap<String, Boolean>()
    }

    @Volatile
    private var isEnabled = false

    private val players = ConcurrentHashMap<UUID, PlayerPermissions>()

    /**
     * Start caching. Called once LuckPerms change events are subscribed to.
     */
    fun enable() {
        if (!isEnabled) {
            isEnabled = true
            plugin.eventManager.registerListener(this)
        }
    }

    /**
     * If [player] has [permission].
     *
     * Implementation notes:
     * - `return player.hasPermission(permission).also { permissions.results[per...`: An invalidation meanwhile drops this map, so a result from before it is never kept.
     */
    fun has(player: Player, permission: String): Boolean {
        if (!isEnabled) {
            return player.hasPermission(permission)
        }

        val uuid = player.uniqueId
        val isOp = player.isOp

        var permissions = players[uuid]
        if (permissions == null || permissions.isOp != isOp) {
            permissions = PlayerPermissions(isOp)
            players[uuid] = permissions
        }

        permissions.results[permission]?.let { return it }

        return player.hasPermission(permission).also { permissions.results[permission] = it }
    }

    /**
     * Forget every result for the player with [uuid].
     */
    fun invalidate(uuid: UUID) {
        players.remove(uuid)
    }

    /**
     * Forget the player's results when they quit.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onQuit(event: PlayerQuitEvent) {
        invalidate(event.player.uniqueId)
    }

    /**
     * Forget the player's results when they change world, as permissions can be per world.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onWorldChange(event: PlayerChangedWorldEvent) {
        invalidate(event.player.uniqueId)
    }
}
