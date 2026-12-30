package wiki.ecohub.core.plugin

import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.command.PluginCommand
import wiki.ecohub.core.Eco
import wiki.ecohub.core.command.commandMap
import wiki.ecohub.core.plugin.LibreforgeDeprecations.REMOVAL_DATE
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger

/**
 * What still answers to libreforge's name while servers move over to eco's: `%libreforge_<placeholder>%`
 * and `/libreforge`, and the `libreforge.command.<command>` permissions in plugin.yml. All of it is removed on [REMOVAL_DATE].
 */
object LibreforgeDeprecations {
    /**
     * The deprecated placeholder prefix.
     */
    const val PLACEHOLDER_PREFIX = "libreforge"
    /**
     * The date the deprecated names stop working.
     */
    const val REMOVAL_DATE = "3 April 2027"

    private val COMMANDS = mapOf(
        "libreforge" to "ecocore"
    )

    private val warnedPlaceholders = ConcurrentHashMap.newKeySet<String>()

    /**
     * Log that the libreforge placeholders, commands and permissions are deprecated.
     *
     * @param logger The logger.
     */
    fun announce(logger: Logger) {
        logger.warning("%libreforge_<placeholder>% placeholders are deprecated, use %eco_<placeholder>% instead.")
        logger.warning("/libreforge is deprecated, use /ecocore instead.")
        logger.warning("libreforge.command.<command> permissions are deprecated, use eco.command.<command> instead.")
        logger.warning("Support for all of these will be removed on $REMOVAL_DATE.")
    }

    /**
     * Warn once per placeholder that a `%libreforge_<placeholder>%` placeholder was used.
     *
     * @param logger The logger.
     * @param placeholder The placeholder, without the prefix.
     */
    fun warnPlaceholder(logger: Logger, placeholder: String) {
        if (warnedPlaceholders.add(placeholder.lowercase())) {
            logger.warning(
                "%${PLACEHOLDER_PREFIX}_$placeholder% is deprecated and will stop working on $REMOVAL_DATE, " +
                    "use %eco_$placeholder% instead."
            )
        }
    }

    /**
     * Replace `/libreforge` with a command that points to its `/ecocore` replacement.
     *
     * @param plugin The plugin to register the commands under.
     */
    fun registerCommands(plugin: EcoPlugin) {
        for ((name, replacement) in COMMANDS) {
            commandMap.getCommand(name)?.unregister(commandMap)
            commandMap.register(plugin.name.lowercase(), DeprecatedCommand(plugin, name, replacement))
        }

        Eco.get().syncCommands()
    }

    /**
     * Runs the replacement itself, past the permission check of the server, so players are told in eco's own words
     * that they lack permission.
     */
    private class DeprecatedCommand(
        private val plugin: EcoPlugin,
        name: String,
        private val replacement: String
    ) : Command(name) {
        override fun execute(sender: CommandSender, label: String, args: Array<out String>): Boolean {
            sender.sendMessage(
                plugin.langYml.getMessage("deprecated-command")
                    .replace(oldValue = "%command%", newValue = label)
                    .replace(oldValue = "%replacement%", newValue = replacement)
                    .replace(oldValue = "%date%", newValue = REMOVAL_DATE)
            )

            val command = commandMap.getCommand(replacement) ?: return false

            return if (command is PluginCommand) {
                command.executor.onCommand(sender, command, replacement, args)
            } else {
                command.execute(sender, replacement, args)
            }
        }

        override fun tabComplete(sender: CommandSender, alias: String, args: Array<out String>): List<String> =
            emptyList()
    }
}
