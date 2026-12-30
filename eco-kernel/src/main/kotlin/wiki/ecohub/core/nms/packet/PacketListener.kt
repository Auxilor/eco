package wiki.ecohub.core.nms.packet

import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Listens to packets.
 *
 * Register listeners by returning them from
 * [EcoPlugin.loadPacketListeners].
 */
interface PacketListener {
    /**
     * Called when a packet is sent to a player.
     *
     * Does nothing by default; override when needed.
     *
     * @param event The event.
     */
    fun onSend(event: PacketEvent) {
    }

    /**
     * Called when a packet is received from a player.
     *
     * Does nothing by default; override when needed.
     *
     * @param event The event.
     */
    fun onReceive(event: PacketEvent) {
    }

    /**
     * Get the priority of the listener.
     *
     * @return The priority, [PacketPriority.NORMAL] by default.
     */
    fun getPriority(): PacketPriority = PacketPriority.NORMAL
}
