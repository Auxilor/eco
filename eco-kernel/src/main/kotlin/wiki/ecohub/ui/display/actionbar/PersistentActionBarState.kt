package wiki.ecohub.ui.display.actionbar

import net.kyori.adventure.text.Component
import org.bukkit.NamespacedKey

/**
 * What a player was last sent, written on the player's thread and read from netty threads.
 */
class PersistentActionBarState {
    /**
     * The last action bar sent, or null if none or cleared.
     */
    @Volatile
    var lastComponent: Component? = null

    /**
     * The key of the bar last sent, or null if none.
     */
    @Volatile
    var lastBarKey: NamespacedKey? = null

    /**
     * When the last bar was sent, in epoch milliseconds.
     */
    @Volatile
    var lastSentAt = 0L

    /**
     * When the pause from another action bar message ends, in epoch milliseconds.
     */
    @Volatile
    var pausedUntil = 0L

    /**
     * When this service last sent an action bar, in epoch milliseconds.
     */
    @Volatile
    var selfSendAt = 0L

    /**
     * If the next tick should send the bar even if it has not changed.
     */
    @Volatile
    var forceRefresh = false
}
