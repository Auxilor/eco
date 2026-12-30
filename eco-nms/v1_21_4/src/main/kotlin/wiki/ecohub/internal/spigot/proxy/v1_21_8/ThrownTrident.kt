package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.event.Listener
import wiki.ecohub.core.nms.entity.ThrownTridentProxy
import wiki.ecohub.core.nms.packet.PacketListener

/**
 * Thrown trident models need the move packets of 1.21.5 and later, so on 1.21.4 tridents keep the vanilla model.
 */
class ThrownTrident : ThrownTridentProxy {
    override fun getListener(): Listener = object : Listener {}

    override fun getPacketListener(): PacketListener = object : PacketListener {}
}
