package wiki.ecohub.rules.holder

import wiki.ecohub.core.plugin
import wiki.ecohub.util.attemptExternal
import java.util.logging.Level

/**
 * Enables, disables and reloads active effects on one dispatcher. A throwing effect is logged and
 * never stops the others.
 */
internal class ActiveEffectRunner(private val dispatcher: Dispatcher<*>) {
    /** Enables [activeEffect]. */
    fun enable(activeEffect: ActiveEffect) {
        safely(activeEffect, "enable") {
            activeEffect.element.enableActive(dispatcher, activeEffect.enabledWith, activeEffect.identifiers)
        }
    }

    /** Disables [activeEffect] with the provided holder it was enabled with. */
    fun disable(activeEffect: ActiveEffect) {
        safely(activeEffect, "disable") {
            activeEffect.element.disableActive(dispatcher, activeEffect.enabledWith, activeEffect.identifiers)
        }
    }

    /**
     * Reload [activeEffect] with the [current] provided holder.
     *
     * Implementation notes:
     * - `if (reloaded)`: A skipped reload leaves the effect applied with the old provided holder.
     */
    fun reload(activeEffect: ActiveEffect, current: ProvidedHolder) {
        var reloaded = false

        safely(activeEffect, "reload") {
            reloaded = activeEffect.element.reloadActive(
                dispatcher,
                activeEffect.enabledWith,
                current,
                activeEffect.identifiers
            )
        }

        if (reloaded) {
            activeEffect.enabledWith = current
        }
    }

    /** Applies [activeEffect] again with the [current] provided holder. */
    fun reapply(activeEffect: ActiveEffect, current: ProvidedHolder) {
        safely(activeEffect, "re-apply") {
            activeEffect.element.reapplyActive(dispatcher, activeEffect.enabledWith, current, activeEffect.identifiers)
            activeEffect.enabledWith = current
        }
    }

    /**
     * If [activeEffect] is still applied, or null if it can't tell. A throwing check counts as
     * applied, so a broken effect is not re-applied on every pass.
     */
    fun isApplied(activeEffect: ActiveEffect): Boolean? {
        val result = attemptExternal {
            activeEffect.element.effect.isApplied(dispatcher, activeEffect.identifiers, activeEffect.enabledWith)
        }

        return result.onFailure { warnFailed(activeEffect, "check", it) }.getOrDefault(true)
    }

    private inline fun safely(activeEffect: ActiveEffect, operation: String, block: () -> Unit) {
        attemptExternal(block).onFailure { warnFailed(activeEffect, operation, it) }
    }

    private fun warnFailed(activeEffect: ActiveEffect, operation: String, failure: Throwable) {
        val message = "Failed to $operation effect ${activeEffect.element.effect.id} " +
            "(${activeEffect.key.holder.holderId}) for ${dispatcher.uuid}"

        if (failure is LinkageError) {
            plugin.logger.warning("$message: ${failure.message.orEmpty()}")
        } else {
            plugin.logger.log(Level.WARNING, message, failure)
        }
    }
}
