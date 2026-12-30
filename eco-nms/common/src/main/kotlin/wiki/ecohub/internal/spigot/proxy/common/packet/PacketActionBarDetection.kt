package wiki.ecohub.internal.spigot.proxy.common.packet

import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.ui.display.actionbar.PersistentActionBarService

/**
 * Tells the [PersistentActionBarService] when another source sends a player an action bar.
 *
 * @param service The action bar service.
 */
class PacketActionBarDetection(
    private val service: PersistentActionBarService
) : PacketListener {
    override fun onSend(event: PacketEvent) {
        when (val packet = event.packet.handle) {
            is ClientboundSetActionBarTextPacket -> service.onForeignActionBar(event.player)
            is ClientboundSystemChatPacket -> if (packet.overlay) service.onForeignActionBar(event.player)
        }
    }
}
