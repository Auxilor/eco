package wiki.ecohub.rules.mutator

import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * A list of mutators.
 */
class MutatorList(
    mutators: List<MutatorBlock<*>>
) : List<MutatorBlock<*>> by (mutators.sortedBy { it.mutator.runOrder.weight }) {
    /**
     * Run every mutator in order, each on the output of the last.
     *
     * @param data The data.
     * @return The mutated data.
     */
    fun mutate(data: TriggerData): TriggerData {
        return this.fold(data) { currentData, block ->
            block.mutate(currentData)
        }
    }

    /**
     * Transform trigger parameters through every mutator in order.
     *
     * @param parameters The parameters before mutation.
     * @return The parameters after mutation.
     */
    fun transform(parameters: Set<TriggerParameter>): Set<TriggerParameter> {
        return this.fold(parameters) { currentParameters, block ->
            block.transform(currentParameters)
        }
    }
}

/**
 * Creates an empty [MutatorList].
 */
fun emptyMutatorList() = MutatorList(emptyList())
