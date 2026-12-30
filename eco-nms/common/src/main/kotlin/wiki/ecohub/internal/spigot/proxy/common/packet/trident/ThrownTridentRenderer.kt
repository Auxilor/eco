package wiki.ecohub.internal.spigot.proxy.common.packet.trident

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent
import io.papermc.paper.event.player.PlayerTrackEntityEvent
import net.minecraft.network.protocol.Packet
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.entity.CraftEntity
import org.bukkit.entity.ItemDisplay
import org.bukkit.entity.Trident
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.util.Transformation
import org.joml.Quaternionf
import org.joml.Vector3f
import wiki.ecohub.core.nms.packet.PacketEvent
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.core.nms.packet.PacketPriority
import wiki.ecohub.game.item.ThrownTridents
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Shows thrown tridents that have a model from [ThrownTridents] as item displays. Paper only.
 */
object ThrownTridentRenderer : Listener, PacketListener {
    private val tridents = ConcurrentHashMap<Int, RenderedTrident>()

    private val shownTridents = ConcurrentHashMap<UUID, MutableMap<Int, RenderedTrident>>()

    private val upright = Quaternionf().rotateX(Math.toRadians(90.0).toFloat())

    /**
     * Track a trident added to a world.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onAdd(event: EntityAddToWorldEvent) {
        register(event.entity as? Trident ?: return)
    }

    /**
     * Track a trident a player starts to see, and send its movement every tick.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onTrack(event: PlayerTrackEntityEvent) {
        val trident = event.entity as? Trident ?: return

        if (register(trident) != null) {
            TridentPacketCodec.sendEveryTick((trident as CraftEntity).handle.`moonrise$getTrackedEntity`().serverEntity)
        }
    }

    /**
     * Forget a trident removed from a world.
     *
     * @param event The event.
     */
    @EventHandler
    fun onRemove(event: EntityRemoveFromWorldEvent) {
        tridents.remove(event.entity.entityId)
    }

    /**
     * Forget the tridents shown to a player who quit.
     *
     * @param event The event.
     */
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        shownTridents.remove(event.player.uniqueId)
    }

    private fun register(trident: Trident): RenderedTrident? {
        val model = ThrownTridents.getThrownModel(trident.itemStack)

        if (model == null || tridents.containsKey(trident.entityId)) {
            return tridents[trident.entityId]
        }

        val handle = (trident.world.createEntity(trident.location, ItemDisplay::class.java) as CraftEntity).handle

        (handle.bukkitEntity as ItemDisplay).apply {
            setItemStack(withModel(trident.itemStack, model))
            teleportDuration = 1
            transformation = Transformation(Vector3f(), upright, Vector3f(1f), Quaternionf())
        }

        return RenderedTrident(trident.uniqueId, handle.type, handle.entityData.nonDefaultValues.orEmpty())
            .also { tridents[trident.entityId] = it }
    }

    private fun withModel(itemStack: ItemStack, model: NamespacedKey): ItemStack {
        val clone = itemStack.clone()
        val meta = clone.itemMeta ?: return clone

        meta.itemModel = model
        clone.itemMeta = meta

        return clone
    }

    override fun getPriority() = PacketPriority.HIGHEST

    override fun onSend(event: PacketEvent) {
        if (tridents.isEmpty() && shownTridents[event.player.uniqueId].isNullOrEmpty()) {
            return
        }

        val packet = event.packet.handle as? Packet<*> ?: return

        TridentPacketTransformer(tridents, shownTridents.computeIfAbsent(event.player.uniqueId) { ConcurrentHashMap() })
            .transform(packet)
            ?.let { event.packet.handle = it }
    }
}
