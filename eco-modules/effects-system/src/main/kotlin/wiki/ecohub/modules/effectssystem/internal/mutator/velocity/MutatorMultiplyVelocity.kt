package wiki.ecohub.modules.effectssystem.internal.mutator.velocity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Scales the velocity by a multiplier, keeping its direction.
 *
 * Registered as the `multiply_velocity` mutator. Reads `multiplier`.
 */
object MutatorMultiplyVelocity : Mutator<NoCompileData>("multiply_velocity") {
    override val description = "Scales the velocity by a multiplier, keeping its direction."

    override val categories = setOf("movement", "meta")

    override val additionalInfo = listOf("A negative multiplier reverses the direction of the velocity.")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The amount to multiply the velocity by.",
            type = ArgType.EXPRESSION,
            example = "1.5"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val velocity = data.velocity?.clone() ?: return data

        return data.copy(
            velocity = velocity.multiply(config.getDoubleFromExpression("multiplier", data))
        )
    }
}
