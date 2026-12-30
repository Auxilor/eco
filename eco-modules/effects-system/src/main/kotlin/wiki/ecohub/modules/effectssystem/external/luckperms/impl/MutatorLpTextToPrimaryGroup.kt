package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.lpUser
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the primary LuckPerms group of the player.
 *
 * Registered as the `lp_text_to_primary_group` mutator.
 */
object MutatorLpTextToPrimaryGroup : Mutator<NoCompileData>("lp_text_to_primary_group") {
    override val description = "Sets the text to the primary LuckPerms group of the player."

    override val categories = setOf("chat", "permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "No-ops if the LuckPerms data of the player is not loaded."
    )

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.TEXT)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val user = data.player?.lpUser ?: return data

        return data.copy(
            text = user.primaryGroup
        )
    }
}
