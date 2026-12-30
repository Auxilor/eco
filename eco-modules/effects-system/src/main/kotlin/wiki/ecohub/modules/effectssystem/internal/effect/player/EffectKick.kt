package wiki.ecohub.modules.effectssystem.internal.effect.player

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Kicks the player from the server with a specified message.
 *
 * Reads `message`.
 */
object EffectKick : Effect<NoCompileData>("kick") {
    override val description = "Kicks the player from the server with a specified message."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "message",
            message = "You must specify the message to kick with!",
            description = "The kick screen message shown to the player.",
            type = ArgType.STRING,
            example = "&cYou have been kicked, %player%."
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        @Suppress("DEPRECATION")
        player.kickPlayer(
            config.getFormattedString("message", config.toPlaceholderContext(data))
        )

        return true
    }
}
