package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket
import org.bukkit.entity.Player
import wiki.ecohub.core.nms.packet.WorkstationPacketProxy
import wiki.ecohub.internal.spigot.proxy.common.toNMS

/**
 * This version's [WorkstationPacketProxy], sending container data.
 */
class WorkstationPacket : WorkstationPacketProxy {
    override fun getOpenContainerId(player: Player): Int =
        player.toNMS().containerMenu.containerId

    override fun sendContainerDataPacket(player: Player, containerId: Int, value: Int) {
        player.toNMS().connection.send(ClientboundContainerSetDataPacket(containerId, 0, value))
    }
}
