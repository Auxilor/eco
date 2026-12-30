package wiki.ecohub.modules.effectssystem.internal.mutator.context

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sets the dispatcher to the current player.
 *
 * Registered as the `player_as_dispatcher` mutator.
 */
object MutatorPlayerAsDispatcher : Mutator<NoCompileData>("player_as_dispatcher") {
    override val description = "Sets the dispatcher to the current player."

    override val categories = setOf("player", "meta")

    override val additionalInfo = listOf("No-ops if the trigger data has no player.")

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            dispatcher = data.player?.toDispatcher() ?: return data
        )
    }
}
