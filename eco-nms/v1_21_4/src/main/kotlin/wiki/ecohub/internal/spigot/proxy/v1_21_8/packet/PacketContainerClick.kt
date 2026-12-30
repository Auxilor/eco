package wiki.ecohub.internal.spigot.proxy.v1_21_8.packet

import net.minecraft.network.protocol.game.ServerboundContainerClickPacket
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.DisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.lastDisplayFrame
import wiki.ecohub.ui.display.Display

/**
 * On 1.21.4 the client sends the whole carried item, not a hash, so it is reverted in place.
 */
object PacketContainerClick : PacketListener {
    override fun onReceive(event: PacketEvent) {
        val packet = event.packet.handle as? ServerboundContainerClickPacket ?: return

        Display.revert(packet.carriedItem.asBukkitStack())
        event.player.lastDisplayFrame = DisplayFrame.EMPTY
    }
}
