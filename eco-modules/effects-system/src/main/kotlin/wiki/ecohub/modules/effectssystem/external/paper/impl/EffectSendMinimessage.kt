package wiki.ecohub.modules.effectssystem.external.paper.impl

import net.kyori.adventure.text.minimessage.MiniMessage
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.placeholder.PlaceholderManager

/**
 * Effect `send_minimessage`.
 *
 * Sends one or more MiniMessage-formatted messages to the player, with optional action bar display.
 * Reads `message` or `messages`, and `action_bar`.
 */
object EffectSendMinimessage : Effect<NoCompileData>("send_minimessage") {
    override val description = "Sends one or more MiniMessage-formatted messages to the player, with optional action bar display."
    override val categories = setOf("chat")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            listOf("message", "messages"),
            "You must specify the message(s) to send!",
            description = "The MiniMessage-formatted message(s) to send. Supports placeholders.",
            type = ArgType.STRING_LIST
        )
        optional(
            "action_bar",
            description = "Whether to display the first message in the action bar instead of chat. Defaults to false.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    private val miniMessage = MiniMessage.miniMessage()

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val messages = config.getStrings(pluralPath = "messages", singularPath = "message")
            .map { it.replace(oldValue = "%player%", newValue = player.name) }
            .map { PlaceholderManager.translatePlaceholders(it, config.toPlaceholderContext(data)) }
            .dropLastWhile { it.isEmpty() }
            .map { miniMessage.deserialize(it) }

        val actionBar = config.getBool("action_bar")

        if (actionBar) {
            player.sendActionBar(messages.first())
        } else {
            for (s in messages) {
                player.sendMessage(s)
            }
        }

        return true
    }
}
