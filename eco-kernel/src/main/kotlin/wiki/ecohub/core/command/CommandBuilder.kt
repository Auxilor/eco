package wiki.ecohub.core.command

import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.Collections

/**
 * Marks the command DSL, so nested blocks can't call into the block around them.
 */
@DslMarker
annotation class CommandDsl

/**
 * Builds a command or subcommand.
 *
 * Handlers get a [Player] sender in players only commands and a [CommandSender] otherwise.
 * Subcommands inherit the permission and the sender type of the command they are in.
 *
 * @param S The sender type handlers get.
 * @property name The name of the command.
 * @property permission The permission required to run the command, or null for none.
 * @property playersOnly Whether only players can run the command.
 */
@CommandDsl
open class CommandBuilder<S : CommandSender> internal constructor(
    protected val name: String,
    protected val permission: String?,
    protected val playersOnly: Boolean
) {
    private var executor: (CommandContext<S>.() -> Unit)? = null

    private var completer: (CommandContext<S>.() -> Collection<String>)? = null

    private val children: MutableList<CommandNode> = Collections.synchronizedList(ArrayList())

    /**
     * Set what runs when the command is executed.
     *
     * Without one, the command sends the `invalid-command` message.
     *
     * @param handler The handler.
     */
    fun executes(handler: CommandContext<S>.() -> Unit) {
        executor = handler
    }

    /**
     * Set the tab completions. Results are filtered to those starting with the argument being
     * typed, and sorted.
     *
     * @param handler Gives the suggestions for the argument being typed, the last of the args.
     */
    fun completes(handler: CommandContext<S>.() -> Collection<String>) {
        completer = handler
    }

    /**
     * Add a subcommand with the same sender type as this command.
     *
     * @param name The subcommand name.
     * @param permission The permission, or null for none. Defaults to this command's permission.
     * @param init The builder.
     */
    fun subcommand(name: String, permission: String? = this.permission, init: CommandBuilder<S>.() -> Unit) {
        children += CommandBuilder<S>(name, permission, playersOnly).apply(init).buildNode()
    }

    /**
     * Add a players only subcommand; its handlers get a [Player].
     *
     * @param name The subcommand name.
     * @param permission The permission, or null for none. Defaults to this command's permission.
     * @param init The builder.
     */
    fun playerSubcommand(name: String, permission: String? = this.permission, init: CommandBuilder<Player>.() -> Unit) {
        children += CommandBuilder<Player>(name, permission, true).apply(init).buildNode()
    }

    /** Builds this command and its subcommands as a node tree. */
    @Suppress("UNCHECKED_CAST")
    internal fun buildNode() = CommandNode(
        name,
        permission,
        playersOnly,
        children.toList(),
        executor as (CommandContext<CommandSender>.() -> Unit)?,
        completer as (CommandContext<CommandSender>.() -> Collection<String>)?
    )
}

/**
 * Builds a top level command.
 *
 * @param S The sender type handlers get.
 * @param plugin The plugin that owns the command.
 * @param name The name of the command.
 * @param permission The permission required to run the command, or null for none.
 * @param playersOnly Whether only players can run the command.
 */
class RootCommandBuilder<S : CommandSender> internal constructor(
    private val plugin: EcoPlugin,
    name: String,
    permission: String?,
    playersOnly: Boolean
) : CommandBuilder<S>(name, permission, playersOnly) {
    private var aliases = emptyList<String>()

    private var description = ""

    /**
     * Set the aliases, used only if the command isn't declared in plugin.yml.
     *
     * @param aliases The aliases.
     */
    fun aliases(vararg aliases: String) {
        this.aliases = aliases.toList()
    }

    /**
     * Set the description, used only if the command isn't declared in plugin.yml.
     *
     * @param description The description.
     */
    fun description(description: String) {
        this.description = description
    }

    /** Builds the command, ready to register. */
    internal fun build() = EcoCommand(plugin, buildNode(), aliases, description)
}

/**
 * Build subcommands without the command they go in.
 *
 * @param name The name of the command they go in.
 * @param permission The permission they need unless they set their own, or null for none.
 * @param init Adds the subcommands.
 * @return The subcommands.
 */
internal fun buildSubcommands(
    name: String,
    permission: String?,
    init: CommandBuilder<CommandSender>.() -> Unit
): List<CommandNode> = CommandBuilder<CommandSender>(name, permission, false).apply(init).buildNode().children

/**
 * Create a command any sender can run; handlers get a [CommandSender].
 *
 * Return it from [EcoPlugin.loadPluginCommands] to register it on enable, or call
 * [EcoCommand.register].
 *
 * @param name The command name.
 * @param permission The permission, or null for none.
 * @param init The builder.
 * @return The command.
 */
fun EcoPlugin.command(
    name: String,
    permission: String?,
    init: RootCommandBuilder<CommandSender>.() -> Unit
): EcoCommand = RootCommandBuilder<CommandSender>(this, name, permission, false).apply(init).build()

/**
 * Create a command only players can run; handlers get a [Player].
 *
 * Return it from [EcoPlugin.loadPluginCommands] to register it on enable, or call
 * [EcoCommand.register].
 *
 * @param name The command name.
 * @param permission The permission, or null for none.
 * @param init The builder.
 * @return The command.
 */
fun EcoPlugin.playerCommand(
    name: String,
    permission: String?,
    init: RootCommandBuilder<Player>.() -> Unit
): EcoCommand = RootCommandBuilder<Player>(this, name, permission, true).apply(init).build()
