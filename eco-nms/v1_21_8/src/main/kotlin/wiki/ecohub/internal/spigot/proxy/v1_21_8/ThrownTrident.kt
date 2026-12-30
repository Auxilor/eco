package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.event.Listener
import wiki.ecohub.core.nms.entity.ThrownTridentProxy
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.packet.trident.ThrownTridentRenderer

/**
 * Renders thrown tridents with [ThrownTridentRenderer].
 */
class ThrownTrident : ThrownTridentProxy {
    override fun getListener(): Listener = ThrownTridentRenderer

    override fun getPacketListener(): PacketListener = ThrownTridentRenderer
}
