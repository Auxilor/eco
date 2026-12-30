package wiki.ecohub.core.nms.packet

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Proxy for sending packets and handling display frames.
 */
interface PacketHandlerProxy {
    /**
     * Send a packet to a player.
     *
     * @param player The player.
     * @param packet The packet.
     */
    fun sendPacket(player: Player, packet: Packet)

    /**
     * Clear the cached display frames of every player.
     */
    fun clearDisplayFrames()

    /**
     * Clear the cached display frame of a player.
     *
     * @param player The player.
     */
    fun clearDisplayFrame(player: Player)

    /**
     * Get the packet listeners eco registers.
     *
     * @param plugin The plugin.
     * @return The listeners.
     */
    fun getPacketListeners(plugin: EcoPlugin): List<PacketListener>
}
