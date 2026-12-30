package wiki.ecohub.modules.effectssystem.internal.mutator.velocity

import org.bukkit.util.Vector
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
 * Sets the velocity to a fixed vector.
 *
 * Registered as the `set_velocity` mutator. Reads `x`, `y` and `z`.
 */
object MutatorSetVelocity : Mutator<NoCompileData>("set_velocity") {
    override val description = "Sets the velocity to a fixed vector."

    override val categories = setOf("movement", "meta")

    override val arguments = arguments {
        optional(
            "x",
            description = "The X component of the velocity.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "0"
        )
        optional(
            "y",
            description = "The Y component of the velocity.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "1.2"
        )
        optional(
            "z",
            description = "The Z component of the velocity.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "0"
        )
    }

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.VELOCITY)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val x = if (config.has("x")) config.getDoubleFromExpression("x", data) else 0.0
        val y = if (config.has("y")) config.getDoubleFromExpression("y", data) else 0.0
        val z = if (config.has("z")) config.getDoubleFromExpression("z", data) else 0.0

        return data.copy(
            velocity = Vector(x, y, z)
        )
    }
}
