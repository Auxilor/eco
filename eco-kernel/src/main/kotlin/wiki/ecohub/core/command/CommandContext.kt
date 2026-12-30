package wiki.ecohub.core.command

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.findKnownPlayer
import wiki.ecohub.ui.text.StringUtils

/**
 * Thrown by [CommandContext.fail] and [CommandContext.reject] to stop a handler and send the
 * sender a message.
 */
class CommandFailure internal constructor(
    /** Sends the failure message to the sender. */
    internal val send: CommandContext<*>.() -> Unit
) : RuntimeException(null, null, false, false)

/**
 * What a command handler runs with: who ran it, the arguments, and helpers to read arguments
 * and reply.
 *
 * Calling [fail] (or an argument helper that fails) from a handler stops it and sends the lang.yml
 * message; this is only caught on the thread the command runs on, so use [reply] and return
 * inside scheduled tasks.
 *
 * @param S The sender type: [Player] for players only commands, otherwise [CommandSender].
 * @property sender The sender.
 * @property args The arguments after the command and any subcommand names.
 * @property plugin The plugin that owns the command.
 */
@CommandDsl
class CommandContext<S : CommandSender> internal constructor(
    val sender: S,
    val args: List<String>,
    val plugin: EcoPlugin
) {
    /**
     * Stop the handler and send the sender a lang.yml message.
     *
     * @param key The lang.yml key.
     */
    fun fail(key: String): Nothing = throw CommandFailure { reply(key) }

    /**
     * Stop the handler and send the sender [message], colour codes translated, for messages
     * that are not a lang.yml key.
     *
     * @param message The message.
     */
    fun reject(message: String): Nothing = throw CommandFailure { sender.sendMessage(StringUtils.format(message)) }

    /**
     * Stop the handler and send the sender a message with [send].
     *
     * @param send Sends the message.
     */
    fun reject(send: (CommandSender) -> Unit): Nothing = throw CommandFailure { send(sender) }

    /**
     * Send the sender a lang.yml message.
     *
     * @param key The lang.yml key.
     * @param replacements Placeholder names, without `%`, to the values that replace them.
     */
    fun reply(key: String, vararg replacements: Pair<String, Any>) {
        sender.sendMessage(
            replacements.fold(plugin.langYml.getMessage(key)) { message, (placeholder, value) ->
                message.replace(oldValue = "%$placeholder%", newValue = value.toString())
            }
        )
    }

    /**
     * Send the sender a lang.yml message without translating placeholders in it first, replacing
     * each `%placeholder%` in [replacements].
     *
     * @param key The lang.yml key.
     * @param replacements Placeholders, without percent signs, to their values.
     */
    fun replyWithoutPlaceholders(key: String, vararg replacements: Pair<String, Any>) {
        sendWithoutPlaceholders(key, replacements.asList())
    }

    /**
     * Get an argument, failing if it is missing.
     *
     * @param index The argument index.
     * @param missingKey The lang.yml key sent if the argument is missing.
     * @return The argument.
     */
    fun argument(index: Int, missingKey: String): String =
        args.getOrNull(index) ?: fail(missingKey)

    /**
     * Get an argument and parse it, failing if it is missing or doesn't parse.
     *
     * @param T The type of the parsed value.
     * @param index The argument index.
     * @param missingKey The lang.yml key sent if the argument is missing.
     * @param invalidKey The lang.yml key sent if [parse] returns null.
     * @param parse Turns the argument into a value, or null if it is invalid.
     * @return The parsed value.
     */
    fun <T : Any> argument(index: Int, missingKey: String, invalidKey: String, parse: (String) -> T?): T =
        parse(argument(index, missingKey)) ?: fail(invalidKey)

    /**
     * Get an online player named by an argument.
     *
     * @param index The argument index.
     * @param missingKey The lang.yml key sent when the argument is missing.
     * @param invalidKey The lang.yml key sent when no such player is online.
     * @return The player.
     */
    fun player(
        index: Int,
        missingKey: String = "must-specify-player",
        invalidKey: String = "invalid-player"
    ): Player = argument(index, missingKey, invalidKey) { Bukkit.getServer().getPlayer(it) }

    /**
     * Get a decimal amount from an argument.
     *
     * @param index The argument index.
     * @return The amount.
     */
    fun double(index: Int): Double =
        argument(index, missingKey = "must-specify-amount", invalidKey = "invalid-amount") { it.toDoubleOrNull() }

    /**
     * Get a whole number amount from an argument.
     *
     * @param index The argument index.
     * @return The amount.
     */
    fun int(index: Int): Int =
        argument(index, missingKey = "must-specify-amount", invalidKey = "invalid-amount") { it.toIntOrNull() }

    /**
     * Get a whole number from an argument, or [default] when it is missing or not a number.
     *
     * @param index The argument index.
     * @param default The value used in its place.
     * @return The number.
     */
    fun intOrDefault(index: Int, default: Int): Int =
        args.getOrNull(index)?.toIntOrNull() ?: default

    /**
     * Get the names of online players, for tab completion.
     *
     * @return The names.
     */
    fun playerNames(): List<String> =
        Bukkit.getServer().onlinePlayers.map { it.name }
}

/**
 * Send the sender the lang.yml message [key] without translating placeholders in it first.
 */
internal fun CommandContext<*>.sendWithoutPlaceholders(key: String, replacements: List<Pair<String, Any>>) {
    sender.sendMessage(
        replacements.fold(
            plugin.langYml.getMessage(key, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
        ) { message, (placeholder, value) ->
            message.replace(oldValue = "%$placeholder%", newValue = value.toString())
        }
    )
}

/**
 * Get a player named by an argument who is online or has joined before.
 *
 * @param index The argument index.
 * @param missingKey The lang.yml key sent when the argument is missing.
 * @param invalidKey The lang.yml key sent when no such player has joined.
 * @return The player.
 */
fun CommandContext<*>.knownPlayer(
    index: Int,
    missingKey: String = "must-specify-player",
    invalidKey: String = "invalid-player"
): OfflinePlayer = argument(index, missingKey, invalidKey) { findKnownPlayer(it) }

/**
 * Tab completions for how many of an item to give.
 */
val itemAmountCompletions = listOf("1", "2", "3", "4", "5", "10", "32", "64")
