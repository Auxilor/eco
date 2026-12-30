package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the identifier of the player's skin.
 *
 * Registered as the `sr_skin_name_to_text` mutator.
 */
object MutatorSrSkinNameToText : Mutator<NoCompileData>("sr_skin_name_to_text") {
    override val description = "Sets the text to the identifier of the player's skin."

    override val categories = setOf("player", "meta")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Skins saved from a player are identified by that player's UUID, not their name. " +
            "URL skins are identified by their URL, and custom skins by their name.",
        "No-ops if there is no player, or the player has no skin set."
    )

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.TEXT)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val player = data.player ?: return data

        return data.copy(
            text = player.lookupSkin().identifier?.identifier ?: return data
        )
    }
}
