package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.network.protocol.Packet
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import wiki.ecohub.core.experienceBars
import wiki.ecohub.core.nms.packet.PacketHandlerProxy
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.core.persistentActionBars
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.internal.spigot.proxy.common.packet.PacketActionBarDetection
import wiki.ecohub.internal.spigot.proxy.common.packet.PacketExperienceBar
import wiki.ecohub.internal.spigot.proxy.common.packet.PacketSeenAdvancements
import wiki.ecohub.internal.spigot.proxy.common.packet.display.PacketHeldItemSlot
import wiki.ecohub.internal.spigot.proxy.common.packet.display.PacketRenameItem
import wiki.ecohub.internal.spigot.proxy.common.packet.display.PacketSetEntityData
import wiki.ecohub.internal.spigot.proxy.common.packet.display.PacketSetSlot
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.clearDisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.clearFrames
import wiki.ecohub.internal.spigot.proxy.v1_21_8.packet.NewItemsPacketOpenWindowMerchant
import wiki.ecohub.internal.spigot.proxy.v1_21_8.packet.NewItemsPacketSetCreativeSlot
import wiki.ecohub.internal.spigot.proxy.v1_21_8.packet.NewItemsPacketWindowItems
import wiki.ecohub.internal.spigot.proxy.v1_21_8.packet.PacketContainerClick
import wiki.ecohub.internal.spigot.proxy.v1_21_8.packet.PacketSetCursorItem
import wiki.ecohub.core.nms.packet.Packet as EcoPacket

/**
 * This version's [PacketHandlerProxy], sending packets, clearing display frames and providing eco's packet listeners.
 */
class PacketHandler : PacketHandlerProxy {
    override fun sendPacket(player: Player, packet: EcoPacket) {
        val craftPlayer = player as? CraftPlayer ?: return

        val handle = packet.handle

        if (handle !is Packet<*>) {
            return
        }

        craftPlayer.handle.connection.send(handle)
    }

    override fun clearDisplayFrames() {
        clearFrames()
    }

    override fun clearDisplayFrame(player: Player) {
        player.clearDisplayFrame()
    }

    override fun getPacketListeners(plugin: EcoPlugin): List<PacketListener> {
        return listOf(
            PacketHeldItemSlot,
            PacketRenameItem,
            NewItemsPacketOpenWindowMerchant,
            NewItemsPacketSetCreativeSlot,
            PacketSetSlot,
            PacketSetEntityData,
            NewItemsPacketWindowItems(plugin),
            PacketContainerClick,
            PacketSetCursorItem,
            PacketActionBarDetection(persistentActionBars),
            PacketExperienceBar(experienceBars),
            PacketSeenAdvancements
        )
    }
}
