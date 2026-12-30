package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.SimpleCommandMap
import org.bukkit.craftbukkit.CraftServer
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.nms.server.BukkitCommandsProxy
import java.lang.reflect.Field

/**
 * This version's [BukkitCommandsProxy], working on CraftBukkit's command map.
 */
class BukkitCommands : BukkitCommandsProxy {
    private val knownCommandsField: Field by lazy {
        SimpleCommandMap::class.java.getDeclaredField("knownCommands")
            .apply {
                isAccessible = true
            }
    }

    @Suppress("UNCHECKED_CAST")
    private val knownCommands: MutableMap<String, Command>
        get() = knownCommandsField.get(getCommandMap()) as MutableMap<String, Command>

    override fun getCommandMap(): SimpleCommandMap = (Bukkit.getServer() as CraftServer).commandMap

    override fun syncCommands() {
        (Bukkit.getServer() as CraftServer).syncCommands()
    }

    override fun unregisterCommand(command: EcoCommand) {
        knownCommands.remove(command.name)
        knownCommands.remove("${command.plugin.name.lowercase()}:${command.name}")
    }
}
