package wiki.ecohub.internal.spigot.proxy.common.packet.display

import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.DisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.lastDisplayFrame
import wiki.ecohub.ui.display.Display

/**
 * Displays the item in outgoing set slot packets, and clears the display frame.
 */
object PacketSetSlot : PacketListener {
    override fun onSend(event: PacketEvent) {
        val packet = event.packet.handle as? ClientboundContainerSetSlotPacket ?: return

        Display.render(packet.item.asBukkitStack(), event.player)

        event.player.lastDisplayFrame = DisplayFrame.EMPTY
    }
}
