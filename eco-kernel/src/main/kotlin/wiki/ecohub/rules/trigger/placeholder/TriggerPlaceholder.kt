package wiki.ecohub.rules.trigger.placeholder

import org.bukkit.event.Listener
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.core.runWhenEnabled
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.trigger.TriggerData

/**
 * A placeholder generated from trigger data for every dispatched trigger.
 *
 * Registered placeholders are event listeners.
 *
 * @property id The placeholder ID.
 */
abstract class TriggerPlaceholder(
    override val id: String
) : Listener, KRegistrable {
    /**
     * Create placeholders for some [data].
     */
    abstract fun createPlaceholders(data: TriggerData): Collection<NamedValue>

    final override fun onRegister() {
        runWhenEnabled {
            plugin.eventManager.unregisterListener(this)
            plugin.eventManager.registerListener(this)
            postRegister()
        }
    }

    /**
     * Called after the placeholder is registered as a listener.
     */
    open fun postRegister() {
    }
}
