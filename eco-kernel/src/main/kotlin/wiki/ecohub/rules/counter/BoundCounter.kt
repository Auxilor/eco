package wiki.ecohub.rules.counter

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.file.DynamicConfigs
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.rules.holder.InjectionScope
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.placeholder.placeholderContext

/*

The current binding system feels a bit messy, so it's all marked as internal since
I'll probably change it later, and I don't want someone to hook into a system
that may break between updates.

 */

/** A [Counter] bound to the [Accumulator] that takes its counts. */
internal data class BoundCounter(
    /** The counter. */
    val counter: Counter,
    /** Takes the counts. */
    val accumulator: Accumulator
) {
    // Only configs that reference a placeholder need trigger placeholders injected.
    private val filterConfigsToInject: List<Config> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        counter.filters.mapTo(linkedSetOf()) { it.config }.filter { DynamicConfigs.hasPlaceholder(it) }
    }

    private val conditionConfigsToInject: List<Config> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        counter.conditions.map { it.config }.filter { DynamicConfigs.hasPlaceholder(it) }
    }

    private val injectIntoConfig: Boolean by lazy(LazyThreadSafetyMode.PUBLICATION) {
        DynamicConfigs.hasPlaceholder(counter.config)
                || counter.valueExpression?.contains('%') == true
                || counter.multiplierExpression?.contains('%') == true
    }

    /**
     * Called only for dispatches of the counter's own trigger (bindings are indexed by trigger).
     */
    fun accept(trigger: DispatchedTrigger) {
        InjectionScope.open { acceptInScope(trigger) }
    }

    // Implementation notes:
    // - `for (config in filterConfigsToInject)`: Inject placeholders before anything reads them, totally not stolen from ElementLike
    private fun acceptInScope(trigger: DispatchedTrigger) {
        val data = trigger.data

        val player = trigger.dispatcher.get<Player>() ?: return
        val value = data.value

        for (config in filterConfigsToInject) {
            config.addInjectablePlaceholder(trigger.placeholders)
        }

        if (!counter.filters.isMet(data)) {
            return
        }

        for (config in conditionConfigsToInject) {
            config.addInjectablePlaceholder(trigger.placeholders)
        }

        if (!counter.conditions.areMetAndTrigger(trigger)) {
            return
        }

        val config = counter.config

        if (injectIntoConfig) {
            config.addInjectablePlaceholder(trigger.placeholders)
        }

        val (argumentsMet, met, notMet) = counter.arguments.checkMet(counter, trigger)

        if (!argumentsMet) {
            notMet.forEach { it.ifNotMet(counter, trigger) }
            return
        }

        met.forEach { it.ifMet(counter, trigger) }

        if (counter.valueExpression != null) {
            val valueFromExpr = evaluateExpression(
                counter.valueExpression,
                placeholderContext(
                    player = player,
                    injectable = config
                )
            )

            accumulator.accept(player, valueFromExpr)
            return
        }

        if (counter.multiplierExpression != null) {
            val multiplier = evaluateExpression(
                counter.multiplierExpression,
                placeholderContext(
                    player = player,
                    injectable = config
                )
            )

            accumulator.accept(player, value * multiplier)
            return
        }

        accumulator.accept(player, value)
    }
}
