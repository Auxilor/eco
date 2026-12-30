package wiki.ecohub.modules.effectssystem.internal.effect.message

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.toComponent

/**
 * Sends one or more chat messages to the player.
 *
 * Reads `action_bar`.
 */
object EffectSendMessage : Effect<NoCompileData>("send_message") {
    override val description = "Sends one or more chat messages to the player."
    override val categories = setOf("chat")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            listOf("message", "messages"),
            "You must specify the message(s) to send!",
            description = "The message or list of messages to send to the player. Supports placeholders.",
            type = ArgType.STRING_LIST,
            example = listOf("Hi %player_name%!", "You have %player_level% levels.")
        )
        optional(
            "action_bar",
            description = "Whether to display the first message in the action bar instead of chat.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val messages = config.getStrings(pluralPath = "messages", singularPath = "message")
            .map { it.replace(oldValue = "%player%", newValue = player.name) }
            .formatEco(config.toPlaceholderContext(data))
            .dropLastWhile { it.isEmpty() }

        val actionBar = config.getBool("action_bar")

        if (actionBar) {
            player.asAudience().sendActionBar(messages.first().toComponent())
        } else {
            for (s in messages) {
                player.asAudience().sendMessage(s.toComponent())
            }
        }

        return true
    }
}
