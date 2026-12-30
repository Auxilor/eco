package wiki.ecohub.modules.effectssystem.internal.mutator.text

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.keyPath
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the material name of the block, e.g. diamond_ore.
 *
 * Registered as the `text_to_block_type` mutator.
 */
object MutatorTextToBlockType : Mutator<NoCompileData>("text_to_block_type") {
    override val description = "Sets the text to the material name of the block, e.g. diamond_ore."

    override val categories = setOf("chat", "block")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.BLOCK becomes TriggerParameter.TEXT
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            text = data.block?.run { type.keyPath.lowercase() }
        )
    }
}
