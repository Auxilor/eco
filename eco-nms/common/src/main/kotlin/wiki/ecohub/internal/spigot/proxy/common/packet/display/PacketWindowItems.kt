package wiki.ecohub.internal.spigot.proxy.common.packet.display

import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.HashedItem
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.internal.spigot.proxy.common.asNMSStack
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.DisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.lastDisplayFrame
import wiki.ecohub.ui.display.Display
import java.util.Objects
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Displays the items and carried item in outgoing container content packets.
 *
 * With `use-display-frame` enabled, unchanged player inventory slots reuse the items from the last [DisplayFrame].
 *
 * @param plugin The plugin, used to read config.
 */
open class PacketWindowItems(
    private val plugin: EcoPlugin
) : PacketListener {
    private val lastKnownWindowIDs = ConcurrentHashMap<UUID, Int>()

    private val field = ClientboundContainerSetContentPacket::class.java
        .declaredFields
        .first { it.type == List::class.java }
        .apply { isAccessible = true }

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

        field.set(packet, newItems.map { it.asNMSStack() })
    }


    /**
     * Implementation notes:
     * - `val hashes = itemStacks.map { Objects.hash(FastItemStack.wrap(it)...`: Hashes of the items as they arrived, before display, so that the next frame can
     *   tell whether the server-side item changed. The item hash leaves out the amount, so it is added here.
     * - `itemStacks[index] = lastFrame.getItem(index.toByte()) ?: itemStacks[in...`: Unchanged since the last frame, so reuse what was sent last time rather
     *   than displaying again.
     * - `val frameMap = mutableMapOf<Byte, HashedItem>()`: The frame caches the items that were actually sent, keyed by the hash of the
     *   items they were made from. Caching the pre-display items instead would send them
     *   out undisplayed the next time the slot was unchanged.
     */
    protected fun modifyWindowItems(
        itemStacks: MutableList<ItemStack>,
        windowId: Int,
        player: Player
    ): MutableList<ItemStack> {
        val openInventory = player.openInventory.topInventory.contents
            .filterNotNull()
            .toHashSet()

        if (plugin.configYml.getBool("use-display-frame") && windowId == 0) {
            val generation = Display.getGeneration()
            val lastFrame = player.lastDisplayFrame

            val hashes = itemStacks.map { Objects.hash(FastItemStack.wrap(it).hashCode(), it.amount) }

            for (index in itemStacks.indices) {
                if (lastFrame.getHash(index.toByte()) == hashes[index]) {
                    itemStacks[index] = lastFrame.getItem(index.toByte()) ?: itemStacks[index]
                } else {
                    Display.render(itemStacks[index], player) { it in openInventory }
                }
            }

            val frameMap = mutableMapOf<Byte, HashedItem>()

            for (index in itemStacks.indices) {
                frameMap[index.toByte()] = HashedItem.from(itemStacks[index], hashes[index])
            }

            player.lastDisplayFrame = DisplayFrame(frameMap, generation)
        } else {
            itemStacks.forEach { Display.render(it, player) { item -> item in openInventory } }
        }

        return itemStacks
    }
}
