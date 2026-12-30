package wiki.ecohub.rules.effect

import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder

/**
 * Called when a permanent effect is disabled for a dispatcher.
 *
 * @property dispatcher The dispatcher.
 * @property effect The effect.
 * @property holder The holder the effect came from.
 */
class EffectDisableEvent(
    val dispatcher: Dispatcher<*>,
    val effect: Effect<*>,
    val holder: ProvidedHolder
) : Event() {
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
