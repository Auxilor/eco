package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the location to the player's current position.
 *
 * Registered as the `location_to_player` mutator.
 */
object MutatorLocationToPlayer : Mutator<NoCompileData>("location_to_player") {
    override val description = "Sets the location to the player's current position."

    override val categories = setOf("location", "player")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.LOCATION
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            location = data.player?.location
        )
    }
}
