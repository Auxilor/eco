package wiki.ecohub.modules.effectssystem.internal.mutator.velocity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the velocity to point in the direction that the location is facing.
 *
 * Registered as the `velocity_to_direction` mutator. Reads `strength`.
 */
object MutatorVelocityToDirection : Mutator<NoCompileData>("velocity_to_direction") {
    override val description = "Sets the velocity to point in the direction that the location is facing."

    override val categories = setOf("movement", "location")

    override val arguments = arguments {
        require(
            name = "strength",
            message = "You must specify the strength!",
            description = "The length of the resulting velocity vector.",
            type = ArgType.EXPRESSION,
            example = "1.5"
        )
    }

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.LOCATION becomes TriggerParameter.VELOCITY
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location ?: return data

        return data.copy(
            velocity = location.direction.normalize()
                .multiply(config.getDoubleFromExpression("strength", data))
        )
    }
}
