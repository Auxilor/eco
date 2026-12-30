package wiki.ecohub.core.nms.packet

import org.bukkit.entity.Player

/**
 * Proxy for sending workstation container packets.
 */
interface WorkstationPacketProxy {
    /**
     * Get the ID of the container a player has open.
     *
     * @param player The player.
     * @return The container ID.
     */
    fun getOpenContainerId(player: Player): Int

    /**
     * Send a container data packet to a player.
     *
     * @param player The player.
     * @param containerId The container ID.
     * @param value The value.
     */
    fun sendContainerDataPacket(player: Player, containerId: Int, value: Int)
}
