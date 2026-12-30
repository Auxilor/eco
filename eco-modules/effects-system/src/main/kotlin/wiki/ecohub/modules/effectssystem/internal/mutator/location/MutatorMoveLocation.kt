package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData
import kotlin.math.cos
import kotlin.math.sin

/**
 * Offsets the location relative to the direction that it is facing.
 *
 * Registered as the `move_location` mutator. Reads `forwards`, `sideways` and `upwards`.
 */
object MutatorMoveLocation : Mutator<NoCompileData>("move_location") {
    override val description = "Offsets the location relative to the direction that it is facing."

    override val categories = setOf("location", "movement")

    override val additionalInfo = listOf(
        "Forwards and sideways offsets ignore the pitch, so they never move the location vertically."
    )

    override val arguments = arguments {
        optional(
            "forwards",
            description = "The distance to move in the direction the location is facing. Negative values move backwards.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "2"
        )
        optional(
            "sideways",
            description = "The distance to move to the right of the direction the location is facing. Negative values move left.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "-1.5"
        )
        optional(
            "upwards",
            description = "The distance to move upwards. Negative values move downwards.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "1"
        )
    }

    /**
     * Implementation notes:
     * - `val forwardX = -sin(yaw)`: The horizontal facing direction; rotating it 90 degrees clockwise gives the right-hand direction.
     */
    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location?.clone() ?: return data

        val forwards = if (config.has("forwards")) config.getDoubleFromExpression("forwards", data) else 0.0
        val sideways = if (config.has("sideways")) config.getDoubleFromExpression("sideways", data) else 0.0
        val upwards = if (config.has("upwards")) config.getDoubleFromExpression("upwards", data) else 0.0

        val yaw = Math.toRadians(location.yaw.toDouble())

        val forwardX = -sin(yaw)
        val forwardZ = cos(yaw)

        location.x += forwardX * forwards - forwardZ * sideways
        location.z += forwardZ * forwards + forwardX * sideways
        location.y += upwards

        return data.copy(location = location)
    }
}
