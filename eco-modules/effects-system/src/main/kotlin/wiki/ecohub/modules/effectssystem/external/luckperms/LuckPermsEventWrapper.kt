package wiki.ecohub.modules.effectssystem.external.luckperms

import net.luckperms.api.event.LuckPermsEvent
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import wiki.ecohub.rules.trigger.TriggerData

/**
 * LuckPerms events are not Bukkit events, so they are wrapped in one to be carried
 * through [TriggerData], which lets filters read them.
 *
 * This event is never called through the Bukkit event system, it only exists as a carrier.
 *
 * @property handle The wrapped LuckPerms event.
 */
class LuckPermsEventWrapper(
    val handle: LuckPermsEvent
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
 * Get the LuckPerms event carried by the trigger's event, if there is one.
 */
internal inline fun <reified T : LuckPermsEvent> Event?.asLuckPermsEvent(): T? =
    (this as? LuckPermsEventWrapper)?.handle as? T
