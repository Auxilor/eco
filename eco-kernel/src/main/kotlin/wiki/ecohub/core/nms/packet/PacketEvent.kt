package wiki.ecohub.core.nms.packet

import org.bukkit.entity.Player
import org.bukkit.event.Cancellable

/**
 * Represents a packet being sent to, or received from, a player.
 *
 * Cancelling the event stops the packet from being sent or handled.
 *
 * @property packet The packet.
 * @property player The player.
 */
open class PacketEvent(
    /**
     * The packet.
     */
    val packet: Packet,
    /**
     * The player that the packet is being sent to, or received from.
     */
    val player: Player
) : Cancellable {
    /**
     * If the event should be cancelled.
     */
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancelled: Boolean) {
        this.cancelled = cancelled
    }
}
