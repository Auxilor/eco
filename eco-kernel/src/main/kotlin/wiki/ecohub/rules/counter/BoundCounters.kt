package wiki.ecohub.rules.counter

import wiki.ecohub.rules.trigger.Trigger
import java.util.Collections

/** Every counter bound to an accumulator, looked up by trigger. */
internal object BoundCounters {
    private val lock = Any()
    private val bindings: MutableMap<Counter, MutableList<BoundCounter>> = Collections.synchronizedMap(mutableMapOf())

    // Immutable once built, so triggers only take the lock after a change.
    @Volatile
    private var byTrigger: Map<Trigger, List<BoundCounter>>? = null

    /** Binds [counter] to [accumulator]; a counter can have several accumulators. */
    fun bind(counter: Counter, accumulator: Accumulator) {
        synchronized(lock) {
            bindings.getOrPut(counter) { mutableListOf() }.add(BoundCounter(counter, accumulator))
            byTrigger = null
        }
    }

    /** Removes every binding of [counter]. */
    fun unbind(counter: Counter) {
        synchronized(lock) {
            bindings.remove(counter)
            byTrigger = null
        }
    }

    /** The bindings whose counter counts [trigger]. */
    fun bindingsFor(trigger: Trigger): List<BoundCounter> {
        val index = byTrigger ?: synchronized(lock) {
            byTrigger ?: bindings.values.flatten().groupBy { it.counter.trigger }.also { byTrigger = it }
        }

        return index[trigger].orEmpty()
    }

    /** If any bound counter counts [trigger]. */
    fun anyCanBeTriggeredBy(trigger: Trigger): Boolean =
        bindingsFor(trigger).isNotEmpty()
}
