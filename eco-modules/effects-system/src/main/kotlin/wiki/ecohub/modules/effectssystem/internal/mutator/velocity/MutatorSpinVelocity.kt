package wiki.ecohub.modules.effectssystem.internal.mutator.velocity

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Rotates the velocity vector around the Y axis by the given angle.
 *
 * Registered as the `spin_velocity` mutator. Reads `angle`.
 */
object MutatorSpinVelocity : Mutator<NoCompileData>("spin_velocity") {
    override val description = "Rotates the velocity vector around the Y axis by the given angle."

    override val categories = setOf("meta")

    override val arguments = arguments {
        require(
            name = "angle",
            message = "You must specify the angle to rotate by!",
            description = "The angle in degrees to rotate the velocity around the Y axis.",
            type = ArgType.EXPRESSION,
            example = "%level% * 5"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val velocity = data.velocity?.clone() ?: return data

        val newVelocity = velocity
            .rotateAroundY(Math.toRadians(config.getDoubleFromExpression("angle", data)))

        return data.copy(
            velocity = newVelocity
        )
    }
}
