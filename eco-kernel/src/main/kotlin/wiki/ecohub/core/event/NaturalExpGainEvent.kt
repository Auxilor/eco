package wiki.ecohub.core.event

import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerExpChangeEvent

/**
 * Event similar to [PlayerExpChangeEvent], except it
 * isn't called if the exp is from a bottle.
 *
 * It is called whenever a player gains experience from any other source, for example
 * from mining, smelting, breeding, fishing, or killing entities.
 *
 * The event is not cancellable. To change or negate the experience gained, modify the
 * backing event with [expChangeEvent].
 *
 * @property expChangeEvent The associated PlayerExpChangeEvent.
 */
open class NaturalExpGainEvent(
    /**
     * The associated [PlayerExpChangeEvent], the event that caused this event.
     * Use this to modify event parameters.
     */
    val expChangeEvent: PlayerExpChangeEvent
) : Event() {
    /**
     * Internal bukkit.
     *
     * @return The handlers.
     */
    override fun getHandlers(): HandlerList = HANDLERS

    /**
     * Static members of [NaturalExpGainEvent].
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
