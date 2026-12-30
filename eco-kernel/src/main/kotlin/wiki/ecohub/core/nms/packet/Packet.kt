@file:JvmName("PacketExtensions")

package wiki.ecohub.core.nms.packet

import org.bukkit.entity.Player
import wiki.ecohub.core.Eco

/**
 * Represents a packet.
 *
 * The handle is the underlying, version-specific packet object, so it should only be
 * touched from NMS-aware code (for example a proxy implementation).
 *
 * @property handle The packet handle.
 */
open class Packet(
    /**
     * The packet handle.
     */
    var handle: Any
) {
    /**
     * Get the packet handle, compatible with the old record-based packet system.
     *
     * @return The packet handle.
     */
    @Deprecated("Use getHandle() instead.")
    fun handle(): Any = handle

    /**
     * Send the packet to a player.
     *
     * @param player The player.
     */
    internal fun send(player: Player) {
        Eco.get().sendPacket(player, this)
    }
}
