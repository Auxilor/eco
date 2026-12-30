package wiki.ecohub.core.event

import org.bukkit.Location
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerMoveEvent

/**
 * Event called when a player jumps.
 *
 * On Paper it is fired from Paper's own jump event; on Spigot the jump is detected from
 * [PlayerMoveEvent] by inspecting the player's upwards velocity.
 *
 * All state (cancellation, from, to) is delegated to the [PlayerMoveEvent] passed to
 * the constructor, so cancelling this event only cancels the movement when that event is a
 * real, live move event, which is the case on Spigot but not on Paper.
 *
 * @param handle The PlayerMoveEvent.
 */
open class PlayerJumpEvent(
    /**
     * The handled event.
     */
    private val handle: PlayerMoveEvent
) : PlayerMoveEvent(handle.player, handle.from, handle.to) {
    /**
     * Internal bukkit.
     *
     * @return The handlers.
     */
    override fun getHandlers(): HandlerList = HANDLERS

    override fun isCancelled(): Boolean = handle.isCancelled

    override fun setCancelled(cancel: Boolean) {
        handle.isCancelled = cancel
    }

    override fun getFrom(): Location = handle.from

    override fun setFrom(from: Location) {
        handle.setFrom(from)
    }

    override fun getTo(): Location = handle.to

    override fun setTo(to: Location) {
        handle.setTo(to)
    }

    /**
     * Static members of [PlayerJumpEvent].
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
        @Suppress("ACCIDENTAL_OVERRIDE")
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
