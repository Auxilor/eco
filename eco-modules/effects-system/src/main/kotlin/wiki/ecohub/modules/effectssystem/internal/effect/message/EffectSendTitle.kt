package wiki.ecohub.modules.effectssystem.internal.effect.message

import net.kyori.adventure.title.TitlePart
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.toComponent

/**
 * Sends a title and subtitle to the player's screen.
 *
 * Reads `title` and `subtitle`.
 */
object EffectSendTitle : Effect<NoCompileData>("send_title") {
    override val description = "Sends a title and subtitle to the player's screen."
    override val categories = setOf("visual", "chat")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "title",
            message = "You must specify the title!",
            description = "The main title text to display. Supports placeholders.",
            type = ArgType.STRING,
            example = "Level Up!"
        )
        require(
            name = "subtitle",
            message = "You must specify the subtitle!",
            description = "The subtitle text to display below the title. Supports placeholders.",
            type = ArgType.STRING,
            example = "You reached level %player_level%!"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val title = config.getString("title")
            .replace(oldValue = "%player%", newValue = player.name)
            .formatEco(config.toPlaceholderContext(data))

        val subtitle = config.getString("subtitle")
            .replace(oldValue = "%player%", newValue = player.name)
            .formatEco(config.toPlaceholderContext(data))

        val audience = player.asAudience()

        audience.sendTitlePart(TitlePart.TITLE, title.toComponent())
        audience.sendTitlePart(TitlePart.SUBTITLE, subtitle.toComponent())

        return true
    }
}
