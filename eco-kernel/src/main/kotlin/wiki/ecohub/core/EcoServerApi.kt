package wiki.ecohub.core

import org.bukkit.NamespacedKey
import org.bukkit.command.CommandMap
import org.bukkit.entity.Player
import org.bukkit.inventory.Recipe
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.nms.packet.Packet

/**
 * Changes the recipes and commands of the server, and sends packets.
 */
interface EcoServerApi {
    /**
     * Get the current server TPS.
     *
     * @return The TPS.
     */
    fun getTPS(): Double

    /**
     * Register a bukkit recipe without resending the recipe packet.
     *
     * @param recipe The recipe.
     */
    fun addBukkitRecipeNoResend(recipe: Recipe)

    /**
     * Reload Bukkit recipes by resending the recipe packet to all players.
     */
    fun reloadBukkitRecipes()

    /**
     * Remove a bukkit recipe without resending the recipe packet.
     *
     * @param key The recipe key.
     * @return If the recipe was successfully removed.
     */
    fun removeBukkitRecipeNoResend(key: NamespacedKey): Boolean

    /**
     * Get the server's command map.
     *
     * Spigot only has it on the server implementation, so it is read from there; Paper also has it
     * on its server API.
     *
     * @return The command map.
     */
    fun getCommandMap(): CommandMap

    /**
     * Sync commands.
     */
    fun syncCommands()

    /**
     * Begin a batch of command (un)registrations. While a batch is open,
     * [syncCommands] calls are deferred and coalesced into a single
     * sync when the batch closes.
     *
     * Nestable - requires a matching [endCommandBatch] per call.
     * Must be called from the main thread.
     */
    fun beginCommandBatch()

    /**
     * End a batch opened with [beginCommandBatch]. When the outermost
     * batch closes, a single [syncCommands] runs if any sync was
     * requested during the batch.
     */
    fun endCommandBatch()

    /**
     * Unregister a command.
     *
     * @param command The command.
     */
    fun unregisterCommand(command: EcoCommand)

    /**
     * Send a packet.
     *
     * @param player The player.
     * @param packet The packet.
     */
    fun sendPacket(player: Player, packet: Packet)
}
