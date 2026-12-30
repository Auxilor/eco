package wiki.ecohub.internal.spigot.proxy.v1_21_8.packet

import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.DisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.lastDisplayFrame
import wiki.ecohub.ui.display.Display

/**
 * Reverts display changes on items set from the creative inventory, and clears the display frame.
 */
object NewItemsPacketSetCreativeSlot : PacketListener {
    override fun onReceive(event: PacketEvent) {
        val packet = event.packet.handle as? ServerboundSetCreativeModeSlotPacket ?: return

        Display.revert(packet.itemStack.asBukkitStack())

        event.player.lastDisplayFrame = DisplayFrame.EMPTY
    }
}
