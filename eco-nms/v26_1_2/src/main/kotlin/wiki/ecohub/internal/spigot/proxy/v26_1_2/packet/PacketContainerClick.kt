package wiki.ecohub.internal.spigot.proxy.v26_1_2.packet

import net.minecraft.network.HashedStack
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.packet.display.CursorOriginals
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.DisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.lastDisplayFrame
import wiki.ecohub.internal.spigot.proxy.v1_21_8.packet.hash

/**
 * Swaps the displayed cursor item in incoming container clicks back to the original from [CursorOriginals].
 */
object PacketContainerClick : PacketListener {
    override fun onReceive(event: PacketEvent) {
        val packet = event.packet.handle as? ServerboundContainerClickPacket ?: return

        val carried = packet.carriedItem as? HashedStack.ActualItem ?: return
        val player = event.player
        val original = CursorOriginals.get(player.uniqueId, carried.hash()) ?: return

        event.packet.handle = ServerboundContainerClickPacket(
            packet.containerId,
            packet.stateId,
            packet.slotNum,
            packet.buttonNum,
            packet.containerInput,
            packet.changedSlots,
            original
        )

        player.lastDisplayFrame = DisplayFrame.EMPTY
    }
}
