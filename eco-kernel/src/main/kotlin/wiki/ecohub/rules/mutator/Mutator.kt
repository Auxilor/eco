package wiki.ecohub.rules.mutator

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.Compilable
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * A mutator that changes trigger data before an element runs, such as swapping the player and
 * victim.
 *
 * @param T The compile data type.
 * @property id The mutator ID.
 */
abstract class Mutator<T>(
    override val id: String
) : Compilable<T>() {
    /**
     * The run order.
     */
    open val runOrder = RunOrder.NORMAL

    /**
     * The parameter transformers.
     */
    protected open val parameterTransformers: Set<TriggerParameterTransformer> = emptySet()

    /**
     * Transform the parameters.
     */
    fun transform(parameters: Set<TriggerParameter>): Set<TriggerParameter> {
        return parameterTransformers.fold(parameters) { acc, transformer ->
            transformer.transform(acc)
        }
    }

    /**
     * Mutate the trigger data.
     *
     * @param data The data.
     * @param config The config.
     * @return The modified data.
     */
    fun mutate(
        data: TriggerData,
        config: MutatorBlock<T>,
    ): TriggerData = mutate(data, config.config, config.compileData)

    /**
     * Mutate the trigger data.
     *
     * @param data The data.
     * @param config The config.
     * @param compileData The compile data.
     * @return The modified data.
     */
    protected abstract fun mutate(
        data: TriggerData,
        config: Config,
        compileData: T
    ): TriggerData
}
