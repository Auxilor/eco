package wiki.ecohub.modules.effectssystem.internal.mutator.location

import org.bukkit.event.player.PlayerTeleportEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the location to where the player was before the teleport.
 *
 * Registered as the `location_to_teleport_origin` mutator.
 */
object MutatorLocationToTeleportOrigin : Mutator<NoCompileData>("location_to_teleport_origin") {
    override val description = "Sets the location to where the player was before the teleport."

    override val categories = setOf("location", "movement")

    override val additionalInfo = listOf("Only applies to the teleport trigger. Other triggers keep their location.")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.EVENT becomes TriggerParameter.LOCATION
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val event = data.event as? PlayerTeleportEvent ?: return data

        return data.copy(
            location = event.from.clone()
        )
    }
}
