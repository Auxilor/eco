package wiki.ecohub.core.plugin.startup

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerLoginEvent

/**
 * Stops players joining while the server is locked, such as when eco failed to start.
 */
object ServerLocking : Listener {
    @Volatile
    private var lockReason: String? = null

    /**
     * Kick a joining player if the server is locked.
     *
     * @param event The event.
     */
    @Suppress("DEPRECATION")
    @EventHandler
    fun handle(event: PlayerLoginEvent) {
        lockReason?.let { event.disallow(PlayerLoginEvent.Result.KICK_OTHER, it) }
    }

    /**
     * Lock the server.
     *
     * @param reason The kick message.
     */
    fun lock(reason: String) {
        lockReason = reason
    }

    /**
     * Unlock the server.
     */
    fun unlock() {
        lockReason = null
    }
}
