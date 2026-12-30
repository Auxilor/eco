package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.textureHash
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the texture hash of the victim's skin.
 *
 * Registered as the `sr_victim_skin_hash_to_text` mutator.
 */
object MutatorSrVictimSkinHashToText : Mutator<NoCompileData>("sr_victim_skin_hash_to_text") {
    override val description = "Sets the text to the texture hash of the victim's skin."

    override val categories = setOf("player", "meta")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "No-ops if the victim isn't a player, or the victim has no skin set."
    )

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.TEXT)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val victim = data.victim as? Player ?: return data

        return data.copy(
            text = victim.lookupSkin().property?.textureHash() ?: return data
        )
    }
}
