package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.textureHash
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the texture hash of the player's skin is one of the given hashes.
 *
 * Registered as the `sr_skin_texture_hash` filter. Reads the `sr_skin_texture_hash` key as the filter value.
 */
object FilterSrSkinTextureHash : Filter<NoCompileData, Collection<String>>("sr_skin_texture_hash") {
    override val description = "Matches when the texture hash of the player's skin is one of the given hashes."

    override val categories = setOf("player")

    override val valueType = ArgType.STRING_LIST

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Passes automatically when there is no player, or the player has no skin set."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val player = data.player ?: return true

        val hash = player.lookupSkin().property?.textureHash() ?: return true

        return value.containsIgnoreCase(hash)
    }
}
