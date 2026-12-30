package wiki.ecohub.core.nms.server

import org.bukkit.command.CommandMap
import wiki.ecohub.core.command.EcoCommand

/**
 * Proxy for the server command map.
 */
interface BukkitCommandsProxy {
    /**
     * Get the server command map.
     *
     * @return The command map.
     */
    fun getCommandMap(): CommandMap

    /**
     * Send the updated command tree to every player.
     */
    fun syncCommands()

    /**
     * Remove a command from the command map.
     *
     * @param command The command.
     */
    fun unregisterCommand(command: EcoCommand)
}
