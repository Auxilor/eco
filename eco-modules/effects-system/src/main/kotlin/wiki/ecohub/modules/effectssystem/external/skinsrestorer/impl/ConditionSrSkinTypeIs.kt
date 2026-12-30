package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import net.skinsrestorer.api.property.SkinType
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinTypeChoices
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player's skin came from the given source.
 *
 * Registered as the `sr_skin_type_is` condition. Reads `type`.
 */
object ConditionSrSkinTypeIs : Condition<NoCompileData>("sr_skin_type_is") {
    override val description = "Passes when the player's skin came from the given source."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires SkinsRestorer to be installed.")

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the skin type!",
            description = "The source of the skin: PLAYER for a skin taken from another player, " +
                "URL for a generated skin, CUSTOM for a skin saved by an admin, or LEGACY.",
            type = ArgType.STRING,
            choices = skinTypeChoices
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

        val type = enumValueOfOrNull<SkinType>(config.getString("type").uppercase()) ?: return false

        return identifier.skinType == type
    }
}
