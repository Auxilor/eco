package wiki.ecohub.rules.mutator

import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.Collections

/**
 * Describes a trigger parameter a mutator makes available.
 *
 * @property parameterIn The parameter it is derived from, or null if it is always added.
 * @property parameterOut The parameter it provides.
 */
data class TriggerParameterTransformer(
    val parameterIn: TriggerParameter?,
    val parameterOut: TriggerParameter
) {
    /**
     * Transform a set of parameters.
     *
     * @param parameters The parameters.
     * @return The parameters with [parameterOut] added.
     */
    fun transform(parameters: Set<TriggerParameter>): Set<TriggerParameter> {
        return parameters.fold<TriggerParameter, MutableSet<TriggerParameter>>(mutableSetOf()) { acc, parameter ->
            if (parameter == parameterIn) {
                acc.apply {
                    add(parameterIn)
                    add(parameterOut)
                }
            } else {
                acc.apply { add(parameter) }
            }
        }.apply { add(parameterOut) }
    }
}

/**
 * Builds parameter transformers; see [parameterTransformers].
 */
class TriggerParameterBuilder {
    private val set: MutableSet<TriggerParameterTransformer> = Collections.synchronizedSet(mutableSetOf())

    /**
     * Add a transformer that derives [other] from this parameter.
     *
     * @param other The parameter provided.
     */
    infix fun TriggerParameter.becomes(other: TriggerParameter) {
        set += TriggerParameterTransformer(parameterIn = this, parameterOut = other)
    }

    /**
     * Add a transformer that always provides [other].
     *
     * @param other The parameter provided.
     */
    fun adds(other: TriggerParameter) {
        set += TriggerParameterTransformer(null, other)
    }

    /** The transformers added. */
    internal fun toSet(): Set<TriggerParameterTransformer> = set
}

/**
 * Build a set of parameter transformers.
 *
 * @param block The builder block.
 * @return The transformers.
 */
fun parameterTransformers(block: TriggerParameterBuilder.() -> Unit): Set<TriggerParameterTransformer> =
    TriggerParameterBuilder().apply(block).toSet()
