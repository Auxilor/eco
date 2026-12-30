package wiki.ecohub.internal.spigot.proxy.common.packet.display

import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.DisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.lastDisplayFrame

/**
 * Clears the player's display frame when they change held slot.
 */
object PacketHeldItemSlot : PacketListener {
    override fun onReceive(event: PacketEvent) {
        if (event.packet.handle !is ServerboundSetCarriedItemPacket) {
            return
        }

        event.player.lastDisplayFrame = DisplayFrame.EMPTY
    }
}
