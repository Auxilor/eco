package wiki.ecohub.rules.condition

import org.bukkit.event.Listener
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.Compilable
import wiki.ecohub.core.runWhenEnabled
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.HolderChange
import wiki.ecohub.rules.holder.HolderSignals
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.SignalScope

/**
 * A condition that must be met for a holder's effects to be active, or for an element to run.
 *
 * Registered conditions are event listeners once enabled.
 *
 * @param T The compile data type.
 * @property id The condition ID.
 */
open class Condition<T> protected constructor(
    override val id: String
) : Compilable<T>(), Listener {
    /**
     * Whether this condition is enabled.
     */
    @Volatile
    open var isEnabled: Boolean = false
        protected set

    /**
     * The change signals that can change this condition's result, or null for a condition that is
     * polled every condition interval.
     */
    open val invalidatedBy: Set<HolderChange>?
        get() = null

    /**
     * If a signal from [invalidatedBy] touching only [scope] can change this condition's result
     * for [holder]. Unknown scopes must return true.
     */
    open fun isInvalidatedBy(scope: SignalScope, holder: ProvidedHolder): Boolean = true

    /**
     * Enable the condition.
     */
    fun enable() {
        if (!isEnabled) {
            runWhenEnabled {
                plugin.eventManager.unregisterListener(this)
                plugin.eventManager.registerListener(this)
            }
        }

        isEnabled = true
    }

    /**
     * Get if the condition is met for a [dispatcher], with a [config], [holder], and [compileData].
     */
    open fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: T
    ): Boolean = true

    final override fun onRegister() {
        runWhenEnabled {
            HolderSignals.registerCondition(this)
            postRegister()
        }
    }

    /**
     * Called after the condition is registered and its signals are hooked up.
     */
    open fun postRegister() {
    }
}
