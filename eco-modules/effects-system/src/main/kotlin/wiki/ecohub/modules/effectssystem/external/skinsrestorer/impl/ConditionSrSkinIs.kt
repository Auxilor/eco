package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Passes when the player's skin is one of the given skins.
 *
 * Registered as the `sr_skin_is` condition. Reads `skin` and `skins`.
 */
object ConditionSrSkinIs : Condition<NoCompileData>("sr_skin_is") {
    override val description = "Passes when the player's skin is one of the given skins."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Skins saved from a player are identified by that player's UUID, not their name. " +
            "URL skins are identified by their URL, and custom skins by their name."
    )

    override val arguments = arguments {
        require(
            listOf("skin", "skins"),
            "You must specify the skin(s)!",
            description = "The skin identifiers to check against.",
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

        val identifier = player.lookupSkin().identifier ?: return false

        return config.getStrings(pluralPath = "skins", singularPath = "skin").containsIgnoreCase(identifier.identifier)
    }
}
