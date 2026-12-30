package wiki.ecohub.core.command

import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.CopyOnWriteArrayList

/**
 * One built command or subcommand: routes arguments down to the deepest matching subcommand,
 * checks permissions and players only, and runs its handlers.
 */
internal class CommandNode(
    /** The name typed to run it. */
    val name: String,
    /** The permission it needs, or null for none. */
    val permission: String?,
    /** If only players can run it. */
    val playersOnly: Boolean,
    children: List<CommandNode>,
    private val executor: (CommandContext<CommandSender>.() -> Unit)?,
    private val completer: (CommandContext<CommandSender>.() -> Collection<String>)?
) {
    /** The subcommands. */
    val children: MutableList<CommandNode> = CopyOnWriteArrayList(children)

    /** Runs this command, or the subcommand [args] names, for [sender]. */
    fun execute(plugin: EcoPlugin, sender: CommandSender, args: List<String>) {
        if (permission != null && sender is Player && !sender.hasPermission(permission)) {
            sender.sendMessage(plugin.langYml.getNoPermission())
            return
        }

        val child = args.firstOrNull()?.let { child(it) }
        if (child != null) {
            child.execute(plugin, sender, args.drop(1))
            return
        }

        if (playersOnly && sender !is Player) {
            sender.sendMessage(plugin.langYml.getMessage("not-player"))
            return
        }

        val context = CommandContext(sender, args, plugin)

        try {
            if (executor == null) {
                context.reply("invalid-command")
            } else {
                executor.invoke(context)
            }
        } catch (failure: CommandFailure) {
            failure.send(context)
        }
    }

    /** The tab completions for [args] that [sender] can see. */
    fun complete(plugin: EcoPlugin, sender: CommandSender, args: List<String>): List<String> {
        if (!sender.canSee(this)) {
            return emptyList()
        }

        if (args.size > 1) {
            child(args[0])?.takeIf { sender.canSee(it) }?.let {
                return it.complete(plugin, sender, args.drop(1))
            }
        }

        val suggestions = mutableListOf<String>()

        if (args.size == 1) {
            children.filter { sender.canSee(it) }.mapTo(suggestions) { it.name }
        }

        if (completer != null && (!playersOnly || sender is Player)) {
            suggestions += try {
                completer.invoke(CommandContext(sender, args, plugin))
            } catch (_: CommandFailure) {
                emptyList()
            }
        }

        val partial = args.lastOrNull().orEmpty()

        return suggestions.filterTo(sortedSetOf()) { it.startsWith(partial, ignoreCase = true) }.toList()
    }

    /** Adds a subcommand, unless its name is taken. Returns if it was added. */
    fun addChild(node: CommandNode): Boolean = child(node.name) == null && children.add(node)

    private fun child(name: String): CommandNode? =
        children.firstOrNull { it.name.equals(name, ignoreCase = true) }

    private fun CommandSender.canSee(node: CommandNode): Boolean =
        node.permission == null || hasPermission(node.permission)
}
