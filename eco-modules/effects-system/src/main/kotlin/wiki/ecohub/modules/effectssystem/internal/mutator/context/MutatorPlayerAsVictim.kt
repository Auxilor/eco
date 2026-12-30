package wiki.ecohub.modules.effectssystem.internal.mutator.context

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the victim to be the triggering player.
 *
 * Registered as the `player_as_victim` mutator.
 */
object MutatorPlayerAsVictim : Mutator<NoCompileData>("player_as_victim") {
    override val description = "Sets the victim to be the triggering player."

    override val categories = setOf("player", "victim")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.VICTIM
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            victim = data.player
        )
    }
}
