package wiki.ecohub.internal.spigot.proxy.v1_21_8.packet

import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.DisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.lastDisplayFrame
import wiki.ecohub.ui.display.Display

/**
 * On 1.21.4 click packets carry the whole item, so no original needs to be kept for them.
 */
object PacketSetCursorItem : PacketListener {
    override fun onSend(event: PacketEvent) {
        val packet = event.packet.handle as? ClientboundSetCursorItemPacket ?: return

        if (packet.contents.isEmpty) {
            return
        }

        Display.render(packet.contents.asBukkitStack(), event.player)
        event.player.lastDisplayFrame = DisplayFrame.EMPTY
    }
}
