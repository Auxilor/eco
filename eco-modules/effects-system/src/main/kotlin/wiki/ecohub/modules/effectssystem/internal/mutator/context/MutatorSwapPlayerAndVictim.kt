package wiki.ecohub.modules.effectssystem.internal.mutator.context

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Swaps the player and the victim around.
 *
 * Registered as the `swap_player_and_victim` mutator.
 */
object MutatorSwapPlayerAndVictim : Mutator<NoCompileData>("swap_player_and_victim") {
    override val description = "Swaps the player and the victim around."

    override val categories = setOf("player", "victim")

    override val additionalInfo = listOf("Sets player to null if the victim is not a Player.")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.VICTIM
        TriggerParameter.VICTIM becomes TriggerParameter.PLAYER
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            player = data.victim as? Player,
            victim = data.player
        )
    }
}
