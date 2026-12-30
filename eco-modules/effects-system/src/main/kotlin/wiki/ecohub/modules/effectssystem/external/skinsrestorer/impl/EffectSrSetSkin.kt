package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.invalidateSkinCache
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.parseSkinVariant
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinApplier
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinVariantChoices
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinsRestorer
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.text.formatEco

/**
 * Sets the player's skin to a player name, a skin URL, or a saved custom skin.
 *
 * Registered as the `sr_set_skin` effect. Reads `skin`, `variant` and `persist`.
 */
object EffectSrSetSkin : Effect<NoCompileData>("sr_set_skin") {
    override val description = "Sets the player's skin to a player name, a skin URL, or a saved custom skin."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "The skin is resolved asynchronously, so it isn't applied on the same tick as the trigger."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "skin",
            message = "You must specify the skin!",
            description = "The skin to apply: a player name, a skin URL, or the name of a saved custom skin. " +
                "Supports placeholders.",
            type = ArgType.STRING,
            example = "Notch"
        )
        optional(
            "variant",
            description = "The skin model variant to use when the skin is generated from a URL.",
            type = ArgType.STRING,
            default = "CLASSIC",
            choices = skinVariantChoices
        )
        optional(
            "persist",
            description = "Whether the skin should be saved, so it stays applied when the player rejoins.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val api = skinsRestorer ?: return false

        val skin = config.getString("skin").formatEco(config.toPlaceholderContext(data))

        if (skin.isEmpty()) {
            return false
        }

        val variant = parseSkinVariant(config.getStringOrNull("variant"))
        val persist = config.getBoolOrNull("persist") != false

        plugin.scheduler.async().run {
            val result = runCatching { api.skinStorage.findOrCreateSkinData(skin, variant).orElse(null) }.getOrNull()

            if (result != null) {
                if (persist) {
                    runCatching { api.playerStorage.setSkinIdOfPlayer(player.uniqueId, result.identifier) }
                }

                runCatching { skinApplier?.applySkin(player, result.property) }

                invalidateSkinCache(player.uniqueId)
            }
        }

        return true
    }
}
