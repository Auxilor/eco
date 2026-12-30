package wiki.ecohub.rules.trigger

import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import wiki.ecohub.rules.holder.Dispatcher

/**
 * Called before a trigger runs any effects. Cancelling it stops the dispatch.
 *
 * @property dispatcher The dispatcher.
 * @property trigger The dispatched trigger.
 */
class TriggerDispatchEvent(
    val dispatcher: Dispatcher<*>,
    val trigger: DispatchedTrigger
) : Event(), Cancellable {
    private var _cancelled = false


    override fun isCancelled() = _cancelled

    override fun setCancelled(cancelled: Boolean) {
        _cancelled = cancelled
    }

    override fun getHandlers() = handlerList

    /**
     * The handler list holder.
     */
    companion object {
        private val handlerList = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}
