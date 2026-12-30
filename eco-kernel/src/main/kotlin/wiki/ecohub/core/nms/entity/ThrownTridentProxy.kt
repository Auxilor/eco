package wiki.ecohub.core.nms.entity

import org.bukkit.event.Listener
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.game.item.ThrownTridents

/**
 * Proxy that renders thrown tridents with the models from [ThrownTridents]. Paper only.
 */
interface ThrownTridentProxy {
    /**
     * Get the listener that tracks thrown tridents.
     *
     * @return The listener.
     */
    fun getListener(): Listener

    /**
     * Get the packet listener that swaps thrown tridents for their models.
     *
     * @return The packet listener.
     */
    fun getPacketListener(): PacketListener
}
