package wiki.ecohub.modules.effectssystem.internal.mutator.location

import org.bukkit.Location
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

private const val BLOCK_CENTRE = 0.5

/**
 * Moves the location to the center of the block that it is inside.
 *
 * Registered as the `center_location` mutator. Reads `center_y`.
 */
object MutatorCenterLocation : Mutator<NoCompileData>("center_location") {
    override val description = "Moves the location to the center of the block that it is inside."

    override val categories = setOf("location", "block")

    override val arguments = arguments {
        optional(
            "center_y",
            description = "If the Y coordinate should be centered too, rather than kept as-is.",
            type = ArgType.BOOLEAN,
            default = "false",
            example = "true"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location ?: return data
        val centerY = config.has("center_y") && config.getBool("center_y")

        return data.copy(
            location = Location(
                location.world,
                location.blockX + BLOCK_CENTRE,
                if (centerY) location.blockY + BLOCK_CENTRE else location.y,
                location.blockZ + BLOCK_CENTRE,
                location.yaw,
                location.pitch
            )
        )
    }
}
