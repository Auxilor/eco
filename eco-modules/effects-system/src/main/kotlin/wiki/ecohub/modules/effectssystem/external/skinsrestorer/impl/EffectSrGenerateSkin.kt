package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import net.skinsrestorer.api.property.SkinIdentifier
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
 * Generates a skin from an image URL through MineSkin, then applies it to the player.
 *
 * Registered as the `sr_generate_skin` effect. Reads `url`, `variant` and `persist`.
 */
object EffectSrGenerateSkin : Effect<NoCompileData>("sr_generate_skin") {
    override val description = "Generates a skin from an image URL through MineSkin, then applies it to the player."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "MineSkin is heavily rate limited, so this should only be run on rare triggers. " +
            "Prefer sr_set_skin with a URL, which reuses skins that have already been generated."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "url",
            message = "You must specify the image URL!",
            description = "The URL of the skin image to generate from. Supports placeholders.",
            type = ArgType.STRING
        )
        optional(
            "variant",
            description = "The skin model variant to generate.",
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

        val url = config.getString("url").formatEco(config.toPlaceholderContext(data))

        if (url.isEmpty()) {
            return false
        }

        val variant = parseSkinVariant(config.getStringOrNull("variant"))
        val persist = config.getBoolOrNull("persist") != false

        plugin.scheduler.async().run {
            val response = runCatching { api.mineSkinAPI.genSkin(url, variant) }.getOrNull()

            if (response != null) {
                runCatching { api.skinStorage.setURLSkinByResponse(url, response) }

                if (persist) {
                    runCatching {
                        api.playerStorage.setSkinIdOfPlayer(
                            player.uniqueId,
                            SkinIdentifier.ofURL(url, response.generatedVariant)
                        )
                    }
                }

                runCatching { skinApplier?.applySkin(player, response.property) }

                invalidateSkinCache(player.uniqueId)
            }
        }

        return true
    }
}
