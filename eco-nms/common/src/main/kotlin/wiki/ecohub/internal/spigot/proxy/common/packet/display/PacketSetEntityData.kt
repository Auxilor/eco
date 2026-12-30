package wiki.ecohub.internal.spigot.proxy.common.packet.display

import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBundlePacket
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.item.ItemStack
import org.bukkit.entity.Player
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.ui.display.Display

/**
 * Displays items in outgoing entity data, including entity data inside bundle packets.
 */
object PacketSetEntityData : PacketListener {
    override fun onSend(event: PacketEvent) {
        val packet = event.packet
        val player = event.player

        when (val handle = packet.handle) {
            is ClientboundSetEntityDataPacket -> handle.displayed(player)?.let { packet.handle = it }
            is ClientboundBundlePacket -> handle.displayed(player)?.let { packet.handle = it }
        }
    }

    private fun ClientboundBundlePacket.displayed(player: Player): ClientboundBundlePacket? {
        var changed = false

        val subPackets = this.subPackets().map { subPacket ->
            (subPacket as? ClientboundSetEntityDataPacket)?.displayed(player)?.also { changed = true } ?: subPacket
        }

        @Suppress("UNCHECKED_CAST")
        return if (changed) ClientboundBundlePacket(subPackets as List<Packet<in ClientGamePacketListener>>) else null
    }

    private fun ClientboundSetEntityDataPacket.displayed(player: Player): ClientboundSetEntityDataPacket? {
        if (this.packedItems.none { it.serializer == EntityDataSerializers.ITEM_STACK }) {
            return null
        }

        return ClientboundSetEntityDataPacket(this.id, this.packedItems.map { displayedCopy(it, player) })
    }

    private fun displayedCopy(value: SynchedEntityData.DataValue<*>, player: Player): SynchedEntityData.DataValue<*> {
        val itemStack = (value.value as? ItemStack)?.takeUnless { it.isEmpty }?.copy() ?: return value

        Display.render(itemStack.asBukkitStack(), player)

        return SynchedEntityData.DataValue(value.id, EntityDataSerializers.ITEM_STACK, itemStack)
    }
}
