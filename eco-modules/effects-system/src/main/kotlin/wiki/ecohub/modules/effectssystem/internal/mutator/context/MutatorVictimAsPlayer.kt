package wiki.ecohub.modules.effectssystem.internal.mutator.context

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the player to be the current victim.
 *
 * Registered as the `victim_as_player` mutator.
 */
object MutatorVictimAsPlayer : Mutator<NoCompileData>("victim_as_player") {
    override val description = "Sets the player to be the current victim."

    override val categories = setOf("player", "victim")

    override val additionalInfo = listOf("Sets player to null if the victim is not a Player.")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.VICTIM becomes TriggerParameter.PLAYER
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            player = data.victim as? Player
        )
    }
}
