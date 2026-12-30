package wiki.ecohub.core.command

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandMap
import org.bukkit.command.CommandSender
import org.bukkit.command.PluginIdentifiableCommand
import org.bukkit.command.TabCompleter
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * A top level command built with [command] or [playerCommand].
 *
 * It isn't live until [register] is called; commands returned from
 * [EcoPlugin.loadPluginCommands] are registered on enable.
 */
class EcoCommand internal constructor(
    /**
     * The plugin that owns the command.
     */
    val plugin: EcoPlugin,
    private val root: CommandNode,
    /**
     * The aliases of the command.
     */
    val aliases: List<String>,
    /**
     * The description of the command.
     */
    val description: String
) : CommandExecutor, TabCompleter {
    /**
     * The command name.
     */
    val name: String
        get() = root.name

    /**
     * The permission, or null for none.
     */
    val permission: String?
        get() = root.permission

    /** If the command has a name or alias, in any case. */
    internal fun isNamed(name: String): Boolean = (aliases + this.name).any { it.equals(name, ignoreCase = true) }

    /**
     * Register the command, taking over the plugin.yml entry if the plugin declares one. A
     * command of the same name from another plugin stays available as `/<plugin>:<name>`. The
     * command map is changed on the global region.
     */
    fun register() {
        Bukkit.getServer().runGlobal {
            val declared = Bukkit.getPluginCommand("${plugin.name.lowercase()}:$name")

            if (declared?.plugin != plugin) {
                unregisterWithoutSync()
                commandMap.register(plugin.name.lowercase(), BukkitCommand(this))
            } else {
                declared.setExecutor(this)
                declared.tabCompleter = this
            }

            Eco.get().syncCommands()
        }
    }

    /**
     * Unregister the command, leaving one of the same name from another plugin as it is. The
     * command map is changed on the global region.
     */
    fun unregister() {
        Bukkit.getServer().runGlobal {
            val current = commandMap.getCommand(name)
            val owner = (current as? PluginIdentifiableCommand)?.plugin

            unregisterWithoutSync()

            if (current != null && owner != null && owner != plugin) {
                commandMap.register(name, owner.name.lowercase(), current)
            }

            Eco.get().syncCommands()
        }
    }

    private fun unregisterWithoutSync() {
        commandMap.getCommand(name)?.unregister(commandMap)
        Eco.get().unregisterCommand(this)
    }

    /**
     * Add subcommands any sender can run. Ones whose name is taken are left out.
     *
     * @param subcommands The subcommands.
     * @return The ones that were added.
     */
    internal fun addSubcommands(subcommands: List<CommandNode>): List<CommandNode> =
        subcommands.filter { root.addChild(it) }

    /**
     * Remove subcommands that [addSubcommands] added.
     *
     * @param subcommands The subcommands.
     */
    internal fun removeSubcommands(subcommands: List<CommandNode>) {
        root.children.removeAll(subcommands)
    }

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        root.execute(plugin, sender, args.toList())
        return true
    }

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): List<String> = root.complete(plugin, sender, args.toList())

    private class BukkitCommand(
        private val command: EcoCommand
    ) : Command(command.name, command.description, "/${command.name}", command.aliases), PluginIdentifiableCommand {
        init {
            permission = command.permission
        }

        override fun execute(sender: CommandSender, label: String, args: Array<out String>): Boolean =
            command.onCommand(sender, this, label, args)

        override fun tabComplete(sender: CommandSender, alias: String, args: Array<out String>): List<String> =
            command.onTabComplete(sender, this, alias, args)

        override fun getPlugin() = command.plugin
    }
}

/**
 * The server's command map.
 */
val commandMap: CommandMap
    get() = Eco.get().getCommandMap()
