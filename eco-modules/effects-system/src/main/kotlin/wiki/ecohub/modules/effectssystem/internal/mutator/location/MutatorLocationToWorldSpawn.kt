package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sets the location to the spawn point of the location's world.
 *
 * Registered as the `location_to_world_spawn` mutator.
 */
object MutatorLocationToWorldSpawn : Mutator<NoCompileData>("location_to_world_spawn") {
    override val description = "Sets the location to the spawn point of the location's world."

    override val categories = setOf("location", "world")

    override val additionalInfo = listOf("No-ops if there is no location to read the world from.")

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val world = data.location?.world ?: return data

        return data.copy(
            location = world.spawnLocation
        )
    }
}
