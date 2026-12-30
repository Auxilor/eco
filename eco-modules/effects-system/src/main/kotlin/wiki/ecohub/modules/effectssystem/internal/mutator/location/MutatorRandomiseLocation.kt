package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Offsets the location by a random amount along each axis.
 *
 * Registered as the `randomise_location` mutator. Reads `x`, `y` and `z`.
 */
object MutatorRandomiseLocation : Mutator<NoCompileData>("randomise_location") {
    override val description = "Offsets the location by a random amount along each axis."

    override val categories = setOf("location")

    override val additionalInfo = listOf(
        "Each axis is offset by a random amount between the negative and the positive of the given value."
    )

    override val arguments = arguments {
        optional(
            "x",
            description = "The maximum distance to offset the X coordinate by, in either direction.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "3"
        )
        optional(
            "y",
            description = "The maximum distance to offset the Y coordinate by, in either direction.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "1"
        )
        optional(
            "z",
            description = "The maximum distance to offset the Z coordinate by, in either direction.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "3"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location?.clone() ?: return data

        val x = if (config.has("x")) config.getDoubleFromExpression("x", data) else 0.0
        val y = if (config.has("y")) config.getDoubleFromExpression("y", data) else 0.0
        val z = if (config.has("z")) config.getDoubleFromExpression("z", data) else 0.0

        location.x += NumberUtils.randFloat(min = -x, max = x)
        location.y += NumberUtils.randFloat(min = -y, max = y)
        location.z += NumberUtils.randFloat(min = -z, max = z)

        return data.copy(location = location)
    }
}
