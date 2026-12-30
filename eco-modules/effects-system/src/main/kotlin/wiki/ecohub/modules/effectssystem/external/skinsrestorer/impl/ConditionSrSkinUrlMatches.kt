package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.textureUrl
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the texture URL of the player's skin contains the given text.
 *
 * Registered as the `sr_skin_url_matches` condition. Reads `url`.
 */
object ConditionSrSkinUrlMatches : Condition<NoCompileData>("sr_skin_url_matches") {
    override val description = "Passes when the texture URL of the player's skin contains the given text."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Matches on a substring of the full texture URL, so a texture hash works here too."
    )

    override val arguments = arguments {
        require(
            name = "url",
            message = "You must specify the URL!",
            description = "The text that the skin's texture URL must contain.",
            type = ArgType.STRING
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        val url = player.lookupSkin().property?.textureUrl() ?: return false

        return url.contains(config.getString("url"), ignoreCase = true)
    }
}
