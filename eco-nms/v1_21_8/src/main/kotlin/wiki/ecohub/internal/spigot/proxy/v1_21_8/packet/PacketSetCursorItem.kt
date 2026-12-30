package wiki.ecohub.internal.spigot.proxy.v1_21_8.packet

import com.google.common.cache.LoadingCache
import net.minecraft.core.component.TypedDataComponent
import net.minecraft.network.HashedStack
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.inventory.ContainerSynchronizer
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.internal.spigot.proxy.common.asBukkitStack
import wiki.ecohub.internal.spigot.proxy.common.packet.display.CursorOriginals
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.DisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.packet.display.frame.lastDisplayFrame
import wiki.ecohub.internal.spigot.proxy.common.toNMS
import wiki.ecohub.ui.display.Display
import java.lang.reflect.Field
import java.util.Objects

/**
 * Implementation notes:
 * - `val sortedAddedComponents = components.addedComponents.entries`: Sort to ensure a consistent hash
 */
fun HashedStack.ActualItem.hash(): Int {
    val item = this.item
    val count = this.count
    val components = this.components

    val sortedAddedComponents = components.addedComponents.entries
        .sortedBy { it.key.toString() }
    val sortedRemovedComponents = components.removedComponents
        .sortedBy { it.toString() }

    return Objects.hash(item, count, sortedAddedComponents, sortedRemovedComponents)
}

/**
 * Displays outgoing cursor items and stores the originals in [CursorOriginals], so clicks can be reverted.
 */
object PacketSetCursorItem : PacketListener {
    /**
     * The field holding the synchronizer that tracks what a player has been sent.
     */
    internal val containerSynchronizerField: Field = ServerPlayer::class.java
        .declaredFields
        .first { it.type == ContainerSynchronizer::class.java }
        .apply { isAccessible = true }

    private fun getCache(synchronizer: ContainerSynchronizer): LoadingCache<TypedDataComponent<*>, Int> {
        @Suppress("UNCHECKED_CAST")
        return synchronizer::class.java
            .declaredFields
            .first { it.type == LoadingCache::class.java }
            .apply { isAccessible = true }
            .get(synchronizer) as LoadingCache<TypedDataComponent<*>, Int>
    }

    override fun onSend(event: PacketEvent) {
        val packet = event.packet.handle as? ClientboundSetCursorItemPacket ?: return

        val contents = packet.contents

        if (contents.isEmpty) {
            return
        }

        val item = contents.asBukkitStack()
        val player = event.player
        val serverPlayer = player.toNMS()

        val containerSynchronizer = checkNotNull(containerSynchronizerField.get(serverPlayer)) as ContainerSynchronizer
        val cache = getCache(containerSynchronizer)

        val original = HashedStack.create(packet.contents, cache::getUnchecked)

        Display.render(item, player)

        val displayed = HashedStack.create(packet.contents, cache::getUnchecked)

        CursorOriginals.put(player.uniqueId, (displayed as HashedStack.ActualItem).hash(), original)

        player.lastDisplayFrame = DisplayFrame.EMPTY
    }
}
