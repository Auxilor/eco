package wiki.ecohub.modules.effectssystem.internal.mutator.text

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the name of the player.
 *
 * Registered as the `text_to_player_name` mutator.
 */
object MutatorTextToPlayerName : Mutator<NoCompileData>("text_to_player_name") {
    override val description = "Sets the text to the name of the player."

    override val categories = setOf("chat", "player")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.TEXT
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            text = data.player?.name
        )
    }
}
