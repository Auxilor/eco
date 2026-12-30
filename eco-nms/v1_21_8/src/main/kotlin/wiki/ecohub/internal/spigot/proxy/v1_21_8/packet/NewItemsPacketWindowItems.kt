package wiki.ecohub.internal.spigot.proxy.v1_21_8.packet

import net.minecraft.core.NonNullList
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.internal.spigot.proxy.common.asNMSStack
import wiki.ecohub.internal.spigot.proxy.common.packet.display.PacketWindowItems
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.DisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.lastDisplayFrame
import wiki.ecohub.ui.display.Display
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import net.minecraft.world.item.ItemStack as NMSItemStack

/**
 * [PacketWindowItems] that sends a new container content packet instead of editing the original.
 *
 * @param plugin The plugin, used to read config.
 */
class NewItemsPacketWindowItems(
    plugin: EcoPlugin
) : PacketWindowItems(plugin) {
    private val lastKnownWindowIDs = ConcurrentHashMap<UUID, Int>()

    /**
     * Implementation notes:
     * - `if (lastKnownID != windowId || windowId != 0)`: If there is any change in window ID at any point,
     *   Remove the last display frame to prevent any potential conflicts.
     *   If the window ID is not zero (not a player inventory), then remove too,
     *   as GUIs are not player inventories.
     */
    override fun onSend(event: PacketEvent) {
        val packet = event.packet.handle as? ClientboundContainerSetContentPacket ?: return
        val player = event.player

        Display.render(packet.carriedItem.asBukkitStack(), player)

        val windowId = packet.containerId

        val lastKnownID = lastKnownWindowIDs[player.uniqueId]
        lastKnownWindowIDs[player.uniqueId] = windowId

        if (lastKnownID != windowId || windowId != 0) {
            player.lastDisplayFrame = DisplayFrame.EMPTY
        }

        val itemStacks = packet.items.map { it.asBukkitStack() }

        val newItems = modifyWindowItems(itemStacks.toMutableList(), windowId, player)

        val newPacket = ClientboundContainerSetContentPacket(
            packet.containerId,
            packet.stateId,
            NonNullList.create<NMSItemStack>().apply { addAll(newItems.map { it.asNMSStack() }) },
            packet.carriedItem,
        )

        event.packet.handle = newPacket
    }
}
