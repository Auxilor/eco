package wiki.ecohub.core.extension

import wiki.ecohub.core.command.CommandNode
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.buildSubcommands
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.ConcurrentHashMap

/**
 * Puts the subcommands of extensions in the main command of their plugin.
 *
 * @param plugin The plugin.
 */
internal class ExtensionSubcommands(private val plugin: EcoPlugin) {
    private class Added(val command: EcoCommand, val subcommands: List<CommandNode>)

    private val added = ConcurrentHashMap<String, Added>()

    /**
     * Add the subcommands of an extension. A name the command already has is logged and left out.
     *
     * @param extension The extension.
     * @param title What the extension is called in log messages.
     */
    fun add(extension: Extension, title: String) {
        val command = plugin.mainCommand
        val subcommands = buildSubcommands(name = command?.name.orEmpty(), permission = command?.permission) {
            extension.addSubcommands(this)
        }

        if (subcommands.isEmpty()) {
            return
        }

        if (command == null) {
            plugin.logger.warning("$title has subcommands, but ${plugin.name} has no main command to add them to")
            return
        }

        val accepted = command.addSubcommands(subcommands)
        added[extension.manifest.id] = Added(command, accepted)

        for (refused in subcommands - accepted.toSet()) {
            plugin.logger.warning("$title can't add /${command.name} ${refused.name}, as it already exists")
        }
    }

    /**
     * Remove the subcommands of an extension.
     *
     * @param extension The extension.
     */
    fun remove(extension: Extension) {
        added.remove(extension.manifest.id)?.run { command.removeSubcommands(subcommands) }
    }
}
