package wiki.ecohub.modules.effectssystem.internal.trigger.group

import wiki.ecohub.core.plugin
import wiki.ecohub.math.evaluateExpressionOrNull
import wiki.ecohub.rules.holder.GlobalDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerGroup
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.placeholder.placeholderContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Trigger group `global_static_<interval>`: fires once globally every `<interval>` ticks,
 * not for any player.
 *
 * `<interval>` is a whole number, or an expression evaluated each tick.
 */
object TriggerGroupGlobalStatic : TriggerGroup("global_static") {
    private val registry = ConcurrentHashMap<Int, TriggerGlobalStatic>()
    private val dynamicRegistry = ConcurrentHashMap<String, TriggerDynamicGlobalStatic>()
    @Volatile
    private var tick = 0

    /**
     * Creates or reuses the trigger for [value].
     *
     * @param value A tick interval, or an expression giving one.
     * @return The trigger, or null if the interval is below 1.
     */
    override fun create(value: String): Trigger? {
        val interval = value.toIntOrNull()

        if (interval == null) {
            return dynamicRegistry.getOrPut(value) { TriggerDynamicGlobalStatic(value) }
        }

        if (interval < 1) {
            return null
        }

        return registry.getOrPut(interval) { TriggerGlobalStatic(interval) }
    }

    /**
     * Starts the timer that counts ticks and dispatches every trigger whose interval is due.
     */
    override fun postRegister() {
        plugin.scheduler.global().runTimer(1, 1) {
            tick++

            for ((interval, trigger) in registry) {
                if (tick % interval == 0) {
                    trigger.dispatch(
                        GlobalDispatcher,
                        TriggerData()
                    )
                }
            }

            for ((_, trigger) in dynamicRegistry) {
                trigger.dispatchIfMet(tick)
            }
        }
    }

    private class TriggerGlobalStatic(interval: Int) : Trigger("global_static_$interval") {
        override val description = "Fires once globally on a fixed tick interval, not tied to any player."

        override val categories = setOf("meta")

        override val parameters = emptySet<TriggerParameter>()
    }

    private class TriggerDynamicGlobalStatic(
        private val expression: String
    ) : Trigger("global_static_expr_${expressionId(expression)}") {
        override val description = "Fires once globally on a tick interval defined by an expression, not tied to any player."

        override val categories = setOf("meta")

        override val parameters = emptySet<TriggerParameter>()

        fun dispatchIfMet(tick: Int) {
            val interval = evaluateExpressionOrNull(
                expression,
                placeholderContext()
            )?.toInt() ?: return

            if (interval < 1 || tick % interval != 0) {
                return
            }

            this.dispatch(
                GlobalDispatcher,
                TriggerData()
            )
        }
    }
}
