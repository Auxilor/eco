package wiki.ecohub.modules.effectssystem.external.plotsquared

import com.plotsquared.core.events.PlotEvent
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import wiki.ecohub.rules.trigger.TriggerData

/**
 * PlotSquared events are not Bukkit events, so they are wrapped in one to be carried
 * through [TriggerData], which lets filters read them.
 *
 * This event is never called through the Bukkit event system, it only exists as a carrier.
 *
 * @property handle The wrapped PlotSquared event.
 */
class PlotSquaredEventWrapper(
    val handle: PlotEvent
) : Event() {
    override fun getHandlers(): HandlerList = HANDLERS

    /**
     * Holds the Bukkit handler list for this event.
     */
    companion object {
        private val HANDLERS = HandlerList()

        /**
         * Get the Bukkit handler list for this event.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}

/**
 * Get the PlotSquared event carried by the trigger's event, if there is one.
 */
internal inline fun <reified T : PlotEvent> Event?.asPlotSquaredEvent(): T? =
    (this as? PlotSquaredEventWrapper)?.handle as? T
