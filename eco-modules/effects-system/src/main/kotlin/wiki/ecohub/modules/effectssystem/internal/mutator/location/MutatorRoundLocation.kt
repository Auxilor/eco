package wiki.ecohub.modules.effectssystem.internal.mutator.location

import org.bukkit.Location
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Snaps the location to the corner of the block that it is inside.
 *
 * Registered as the `round_location` mutator.
 */
object MutatorRoundLocation : Mutator<NoCompileData>("round_location") {
    override val description = "Snaps the location to the corner of the block that it is inside."

    override val categories = setOf("location", "block")

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location ?: return data

        return data.copy(
            location = Location(
                location.world,
                location.blockX.toDouble(),
                location.blockY.toDouble(),
                location.blockZ.toDouble(),
                location.yaw,
                location.pitch
            )
        )
    }
}
