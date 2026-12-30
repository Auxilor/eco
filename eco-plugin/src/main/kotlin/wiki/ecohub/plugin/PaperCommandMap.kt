package wiki.ecohub.plugin

import org.bukkit.Bukkit
import org.bukkit.command.CommandMap

/**
 * Paper has the command map on its server API. Only loaded on Paper, so Spigot never resolves
 * the Paper method.
 */
internal object PaperCommandMap {
    /**
     * Get the server's command map.
     *
     * @return The command map.
     */
    fun get(): CommandMap = Bukkit.getServer().commandMap
}
