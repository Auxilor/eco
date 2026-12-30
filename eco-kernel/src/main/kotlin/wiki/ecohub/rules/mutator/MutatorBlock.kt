package wiki.ecohub.rules.mutator

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.Compiled
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * A single mutator config block.
 */
class MutatorBlock<T> internal constructor(
    /**
     * The mutator.
     */
    val mutator: Mutator<T>,
    override val config: Config,
    override val compileData: T
): Compiled<T> {
    /**
     * Mutate trigger data.
     *
     * @param data The data.
     * @return The mutated data.
     */
    fun mutate(data: TriggerData) =
        mutator.mutate(data, this)

    /**
     * Transform the trigger parameters this mutator provides.
     *
     * @param parameters The parameters before mutation.
     * @return The parameters after mutation.
     */
    fun transform(parameters: Set<TriggerParameter>) =
        mutator.transform(parameters)
}
