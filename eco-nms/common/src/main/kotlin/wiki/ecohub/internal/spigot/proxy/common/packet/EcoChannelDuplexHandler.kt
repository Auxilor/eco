package wiki.ecohub.internal.spigot.proxy.common.packet

import io.netty.channel.ChannelDuplexHandler
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelPromise
import org.bukkit.Bukkit
import wiki.ecohub.core.event.handleReceive
import wiki.ecohub.core.event.handleSend
import wiki.ecohub.core.nms.packet.Packet
import wiki.ecohub.core.nms.packet.PacketEvent
import java.util.UUID

/**
 * Netty handler that passes a player's packets through eco's packet listeners.
 *
 * Cancelled packets are dropped.
 *
 * @param uuid The player's UUID.
 */
class EcoChannelDuplexHandler(
    private val uuid: UUID
) : ChannelDuplexHandler() {

    override fun channelRead(ctx: ChannelHandlerContext, msg: Any) {
        val player = Bukkit.getServer().getPlayer(uuid)

        if (player != null) {
            val event = PacketEvent(Packet(msg), player)

            event.handleReceive()

            if (!event.isCancelled) {
                super.channelRead(ctx, event.packet.handle)
            }
        } else {
            super.channelRead(ctx, msg)
        }
    }

    override fun write(ctx: ChannelHandlerContext, msg: Any, promise: ChannelPromise) {
        val player = Bukkit.getServer().getPlayer(uuid)

        if (player != null) {
            val event = PacketEvent(Packet(msg), player)

            event.handleSend()

            if (!event.isCancelled) {
                super.write(ctx, event.packet.handle, promise)
            }
        } else {
            super.write(ctx, msg, promise)
        }
    }
}
