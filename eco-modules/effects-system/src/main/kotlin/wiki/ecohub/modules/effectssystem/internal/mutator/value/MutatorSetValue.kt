package wiki.ecohub.modules.effectssystem.internal.mutator.value

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.injectValuesFrom
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the value to the result of an expression.
 *
 * Registered as the `set_value` mutator. Reads `value`.
 */
object MutatorSetValue : Mutator<NoCompileData>("set_value") {
    override val description = "Sets the value to the result of an expression."

    override val categories = setOf("value", "meta")

    override val additionalInfo = listOf(
        "%value% and %altvalue% in the expression are the live values, so they include the changes made by any mutators that ran before this one."
    )

    override val arguments = arguments {
        require(
            name = "value",
            message = "You must specify the value!",
            description = "The expression to set the value to.",
            type = ArgType.EXPRESSION,
            example = "%value% * 2"
        )
    }

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.VALUE)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        config.injectValuesFrom(data)

        return data.copy(
            value = config.getDoubleFromExpression("value", data)
        )
    }
}
