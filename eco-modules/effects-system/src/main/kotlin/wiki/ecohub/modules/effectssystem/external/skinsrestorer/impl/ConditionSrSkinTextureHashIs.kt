package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.textureHash
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Passes when the texture hash of the player's skin is one of the given hashes.
 *
 * Registered as the `sr_skin_texture_hash_is` condition. Reads `hash` and `hashes`.
 */
object ConditionSrSkinTextureHashIs : Condition<NoCompileData>("sr_skin_texture_hash_is") {
    override val description = "Passes when the texture hash of the player's skin is one of the given hashes."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "The texture hash is the last part of a Minecraft texture URL, and identifies the exact image."
    )

    override val arguments = arguments {
        require(
            listOf("hash", "hashes"),
            "You must specify the texture hash(es)!",
            description = "The texture hashes to check against.",
            type = ArgType.STRING_LIST
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        val hash = player.lookupSkin().property?.textureHash() ?: return false

        return config.getStrings(pluralPath = "hashes", singularPath = "hash").containsIgnoreCase(hash)
    }
}
