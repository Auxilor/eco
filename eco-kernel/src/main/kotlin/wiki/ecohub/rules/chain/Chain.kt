package wiki.ecohub.rules.chain

import wiki.ecohub.math.weight.WeightedList
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerBlank
import wiki.ecohub.rules.trigger.TriggerData

/**
 * A list of effect blocks.
 */
class Chain internal constructor(
    effects: WeightedList<ChainElement<*>>,
    private val executor: ChainExecutor
) : WeightedList<ChainElement<*>>(
    effects.sortedBy {
        it.runOrder.weight
    }
) {
    /**
     * The total run order weight of every element in the chain.
     */
    val weight = effects.sumOf { it.runOrder.weight }

    /**
     * Trigger the chain.
     *
     * If the trigger data has a different dispatcher to the trigger, the data is copied with the
     * trigger's dispatcher first.
     *
     * @param trigger The trigger.
     * @param executor The executor, defaults to the chain's own.
     * @return If any element triggered.
     */
    fun trigger(
        trigger: DispatchedTrigger,
        executor: ChainExecutor = this.executor
    ): Boolean {
        val triggerWithDispatcher = if (trigger.data.dispatcher == trigger.dispatcher) {
            trigger
        } else {
            DispatchedTrigger(
                trigger.dispatcher,
                trigger.trigger,
                trigger.data.copy(dispatcher = trigger.dispatcher)
            ).inheritPlaceholders(trigger)
        }

        return executor.execute(this, triggerWithDispatcher)
    }

    /**
     * Trigger the chain for a dispatcher with no specific trigger.
     *
     * @param dispatcher The dispatcher.
     * @param data The trigger data, defaults to data for the dispatcher alone.
     * @param trigger The trigger, defaults to `TriggerBlank`.
     * @param executor The executor, defaults to the chain's own.
     * @return If any element triggered.
     */
    fun trigger(
        dispatcher: Dispatcher<*>,
        data: TriggerData = TriggerData(dispatcher = dispatcher, player = dispatcher.get()),
        trigger: Trigger = TriggerBlank,
        executor: ChainExecutor = this.executor
    ): Boolean = trigger(DispatchedTrigger(dispatcher, trigger, data), executor)
}
