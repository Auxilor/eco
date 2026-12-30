package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Moves the location up or down to the highest block at its X and Z coordinates.
 *
 * Registered as the `location_to_highest_block` mutator. Reads `offset`.
 */
object MutatorLocationToHighestBlock : Mutator<NoCompileData>("location_to_highest_block") {
    override val description = "Moves the location up or down to the highest block at its X and Z coordinates."

    override val categories = setOf("location", "world")

    override val arguments = arguments {
        optional(
            "offset",
            description = "The amount to add to the Y coordinate of the highest block.",
            type = ArgType.EXPRESSION,
            default = "1",
            example = "1"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location?.clone() ?: return data
        val world = location.world ?: return data

        val offset = if (config.has("offset")) config.getDoubleFromExpression("offset", data) else 1.0

        location.y = world.getHighestBlockYAt(location).toDouble() + offset

        return data.copy(location = location)
    }
}
