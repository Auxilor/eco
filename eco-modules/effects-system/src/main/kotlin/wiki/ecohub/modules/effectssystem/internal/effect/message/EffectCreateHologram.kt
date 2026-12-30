package wiki.ecohub.modules.effectssystem.internal.effect.message

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedStrings
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.provider.hologram.HologramManager
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Creates a temporary hologram at the trigger location.
 *
 * Reads `text` and `duration`.
 */
object EffectCreateHologram : Effect<NoCompileData>("create_hologram") {
    override val description = "Creates a temporary hologram at the trigger location."
    override val categories = setOf("visual")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "text",
            message = "You must specify the text to display!",
            description = "The lines of text to show on the hologram. Supports placeholders.",
            type = ArgType.STRING_LIST,
            example = listOf("&6%player%", "&7Level %level%")
        )
        require(
            name = "duration",
            message = "You must specify the duration to display for!",
            description = "How long to show the hologram, in ticks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false

        val duration = config.getDoubleFromExpression("duration", data)
        val text = config.getFormattedStrings("text", data)

        val hologram = HologramManager.createHologram(location, text)

        plugin.scheduler.atLocation(location).runLater(duration.toLong()) {
            hologram.remove()
        }

        return true
    }
}
