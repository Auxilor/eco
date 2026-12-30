package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.lpMetaData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the active LuckPerms prefix of the player.
 *
 * Registered as the `lp_text_to_prefix` mutator.
 */
object MutatorLpTextToPrefix : Mutator<NoCompileData>("lp_text_to_prefix") {
    override val description = "Sets the text to the active LuckPerms prefix of the player."

    override val categories = setOf("chat", "permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "No-ops if the player has no prefix."
    )

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.TEXT)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val prefix = data.player?.lpMetaData?.prefix ?: return data

        return data.copy(
            text = prefix
        )
    }
}
