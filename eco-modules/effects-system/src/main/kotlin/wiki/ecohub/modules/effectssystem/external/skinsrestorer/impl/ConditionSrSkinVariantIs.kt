package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.parseSkinVariant
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinVariantChoices
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.variant
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player's skin uses the given model variant.
 *
 * Registered as the `sr_skin_variant_is` condition. Reads `variant`.
 */
object ConditionSrSkinVariantIs : Condition<NoCompileData>("sr_skin_variant_is") {
    override val description = "Passes when the player's skin uses the given model variant."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "CLASSIC is the four pixel wide arm model, SLIM is the three pixel wide one."
    )

    override val arguments = arguments {
        require(
            name = "variant",
            message = "You must specify the skin variant!",
            description = "The skin model variant to check for.",
            type = ArgType.STRING,
            choices = skinVariantChoices
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        val lookup = player.lookupSkin()

        val variant = lookup.identifier?.skinVariant
            ?: lookup.property?.variant()
            ?: return false

        return variant == parseSkinVariant(config.getString("variant"))
    }
}
