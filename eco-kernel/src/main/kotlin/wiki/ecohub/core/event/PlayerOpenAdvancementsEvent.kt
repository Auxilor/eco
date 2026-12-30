package wiki.ecohub.core.event

import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Event called when a player opens their advancements screen.
 *
 * The advancements screen is drawn by the client, so this is detected from the packet the
 * client sends when the screen opens. Switching tabs while the screen is open does not
 * call this event again.
 *
 * This event is asynchronous: it is called from the player's network thread, so listeners
 * must schedule any work that touches the world onto the appropriate thread.
 *
 * @property player The player.
 */
open class PlayerOpenAdvancementsEvent(
    /**
     * The player who opened their advancements screen.
     */
    val player: Player
) : Event(true) {
    /**
     * Internal bukkit.
     *
     * @return The handlers.
     */
    override fun getHandlers(): HandlerList = HANDLERS

    /**
     * Static members of [PlayerOpenAdvancementsEvent].
     */
    companion object {
        /**
         * Internal bukkit.
         */
        private val HANDLERS = HandlerList()

        /**
         * Internal bukkit.
         *
         * @return The handlers.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
