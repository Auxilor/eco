package wiki.ecohub.modules.effectssystem.internal.effect.message

import org.bukkit.Bukkit
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.formatEco

/**
 * Broadcasts one or more messages to all online players.
 */
object EffectBroadcast : Effect<NoCompileData>("broadcast") {
    override val description = "Broadcasts one or more messages to all online players."
    override val categories = setOf("chat")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            listOf("message", "messages"),
            "You must specify the message(s) to send!",
            description = "The message(s) to broadcast to all players.",
            type = ArgType.STRING_LIST,
            example = listOf("&aWelcome to the server, %player%!")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val messages = config.getStrings(pluralPath = "messages", singularPath = "message")
            .map { it.replace(oldValue = "%player%", newValue = data.player?.name ?: "%player%") }
            .formatEco(config.toPlaceholderContext(data))
            .dropLastWhile { it.isEmpty() }

        for (message in messages) {
            @Suppress("DEPRECATION")
            Bukkit.getServer().broadcastMessage(message)
        }

        return true
    }
}
