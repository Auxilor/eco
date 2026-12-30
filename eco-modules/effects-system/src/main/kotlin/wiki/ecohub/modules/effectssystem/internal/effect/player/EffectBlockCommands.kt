package wiki.ecohub.modules.effectssystem.internal.effect.player

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerCommandPreprocessEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.ui.text.formatEco
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Prevents the player from using specific commands while the holder is active.
 *
 * Reads `commands` and `messages`.
 */
object EffectBlockCommands : Effect<NoCompileData>("block_commands") {
    override val description = "Prevents the player from using specific commands while the holder is active."
    override val categories = setOf("player", "chat")

    override val arguments = arguments {
        require(
            name = "commands",
            message = "You must specify the commands to block!",
            description = "The list of command names to block (without the leading slash).",
            type = ArgType.STRING_LIST
        )
        optional(
            "messages",
            description = "Messages to send to the player when a blocked command is attempted.",
            type = ArgType.STRING_LIST,
            example = listOf("&cYou can't use that command right now!", "&7Complete your quest first.")
        )
    }

    private val players = ConcurrentHashMap<UUID, ConcurrentHashMap<UUID, List<String>>>()
    private val messages = ConcurrentHashMap<UUID, List<String>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        players.getOrPut(dispatcher.uuid) { ConcurrentHashMap() }[identifiers.uuid] = config.getStrings("commands")
        val configMessages = config.getStringsOrNull("messages")
        if (configMessages != null) {
            messages[identifiers.uuid] = configMessages
        } else {
            messages.remove(identifiers.uuid)
        }
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        players[dispatcher.uuid]?.remove(identifiers.uuid)
        messages.remove(identifiers.uuid)
    }

    /**
     * Cancels blocked commands and sends the configured messages.
     *
     * @param event The command event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerCommandPreprocessEvent) {
        val player = event.player

        val effects = players[player.uniqueId] ?: return

        var command = event.message.split(" ").getOrNull(0) ?: return
        if (command.startsWith("/")) {
            command = command.substring(1)
        }

        val blocking = effects.entries.firstOrNull { (_, commands) -> commands.any { it.equals(command, ignoreCase = true) } }
            ?: return

        event.isCancelled = true
        messages[blocking.key].orEmpty().forEach { player.sendMessage(it.formatEco(player)) }
    }
}
