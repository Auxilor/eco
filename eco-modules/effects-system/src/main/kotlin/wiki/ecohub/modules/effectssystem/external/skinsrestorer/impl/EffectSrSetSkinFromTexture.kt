package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import net.skinsrestorer.api.property.SkinProperty
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.invalidateSkinCache
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.skinApplier
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.text.formatEco

/**
 * Applies a raw skin texture, made up of a value and a signature, to the player.
 *
 * Registered as the `sr_set_skin_from_texture` effect. Reads `value` and `signature`.
 */
object EffectSrSetSkinFromTexture : Effect<NoCompileData>("sr_set_skin_from_texture") {
    override val description = "Applies a raw skin texture, made up of a value and a signature, to the player."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "The skin is not saved, so it is lost when the player rejoins. Use sr_set_skin to save a skin."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "value",
            message = "You must specify the texture value!",
            description = "The base64 texture value of the skin. Supports placeholders.",
            type = ArgType.STRING
        )
        require(
            name = "signature",
            message = "You must specify the texture signature!",
            description = "The signature that goes with the texture value. Supports placeholders.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val context = config.toPlaceholderContext(data)

        val value = config.getString("value").formatEco(context)
        val signature = config.getString("signature").formatEco(context)

        if (value.isEmpty() || signature.isEmpty()) {
            return false
        }

        val property = SkinProperty.of(value, signature)

        plugin.scheduler.async().run {
            runCatching { skinApplier?.applySkin(player, property) }

            invalidateSkinCache(player.uniqueId)
        }

        return true
    }
}
