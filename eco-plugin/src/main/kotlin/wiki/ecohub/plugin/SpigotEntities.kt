package wiki.ecohub.plugin

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.entity.Entity
import org.bukkit.entity.Mob
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.util.Vector
import wiki.ecohub.core.Eco
import wiki.ecohub.core.EcoEntityApi
import wiki.ecohub.core.nms.entity.DummyEntityFactoryProxy
import wiki.ecohub.core.nms.entity.EntityControllerFactoryProxy
import wiki.ecohub.core.nms.entity.HologramProxy
import wiki.ecohub.core.nms.entity.PlayerHandlerProxy
import wiki.ecohub.core.nms.item.ItemUseProxy
import wiki.ecohub.core.nms.server.ExtendedPersistentDataContainerFactoryProxy
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.startup.FoliaSupport
import wiki.ecohub.external.hologram.EcoHologram
import wiki.ecohub.game.drop.EcoDropQueue
import wiki.ecohub.game.drop.EcoFastCollatedDropQueue
import wiki.ecohub.game.entity.ai.EntityController
import wiki.ecohub.provider.hologram.Hologram
import wiki.ecohub.provider.hologram.HologramOptions

/**
 * Creates and controls entities through the NMS proxies.
 */
internal object SpigotEntities : EcoEntityApi {
    private val ecoPlugin
        get() = Eco.get().getEcoPlugin()

    override fun createDropQueue(player: Player) =
        if (ecoPlugin.configYml.getBool("use-fast-collated-drops")) EcoFastCollatedDropQueue(player) else EcoDropQueue(player)

    override fun createDummyEntity(location: Location): Entity {
        warnIfNotOwned(location, "Creating a dummy entity")

        return ecoPlugin.getProxy(DummyEntityFactoryProxy::class.java).createDummyEntity(location)
    }

    override fun createHologram(location: Location, options: HologramOptions): Hologram {
        warnIfNotOwned(location, "Creating a hologram")

        val handle = ecoPlugin.getProxy(HologramProxy::class.java).createHandle(location, options)
        return EcoHologram(handle, location, options, (ecoPlugin as EcoSpigotPlugin).hologramTracker)
    }

    override fun <T : Mob> createEntityController(mob: T): EntityController<T> {
        warnIfNotOwned(mob, "Creating an entity controller")

        return ecoPlugin.getProxy(EntityControllerFactoryProxy::class.java).createEntityController(mob)
    }

    override fun adaptPdc(container: PersistentDataContainer) =
        ecoPlugin.getProxy(ExtendedPersistentDataContainerFactoryProxy::class.java).adapt(container)

    override fun newPdc() =
        ecoPlugin.getProxy(ExtendedPersistentDataContainerFactoryProxy::class.java).newPdc()

    override fun isOwnedByCurrentRegion(location: Location): Boolean =
        if (Platform.current.isFolia) Bukkit.getServer().isOwnedByCurrentRegion(location) else true

    override fun isOwnedByCurrentRegion(entity: Entity): Boolean =
        if (Platform.current.isFolia) Bukkit.getServer().isOwnedByCurrentRegion(entity) else true

    override fun giveExpAndApplyMending(player: Player, amount: Int, applyMending: Boolean) {
        onEntity(player) {
            ecoPlugin.getProxy(PlayerHandlerProxy::class.java).giveExpAndApplyMending(player, amount, applyMending)
        }
    }

    override fun useItemOn(player: Player, hand: EquipmentSlot, block: Block, face: BlockFace, clickedPosition: Vector?) =
        ecoPlugin.getProxy(ItemUseProxy::class.java).useItemOn(player, hand, block, face, clickedPosition)

    /**
     * Warn once when a region-bound call is made from a thread that does not own the
     * region. Does not stop the call: Folia will refuse it and say so far more precisely
     * than this can, and off Folia there is nothing to warn about.
     */
    private fun warnIfNotOwned(location: Location, what: String) {
        if (!isOwnedByCurrentRegion(location)) {
            FoliaSupport.isUnsupported("$what from outside its region")
        }
    }

    /**
     * Warn once when a region-bound call is made from a thread that does not own the
     * region containing an entity. See [warnIfNotOwned] for the location overload.
     */
    private fun warnIfNotOwned(entity: Entity, what: String) {
        if (!isOwnedByCurrentRegion(entity)) {
            FoliaSupport.isUnsupported("$what from outside its region")
        }
    }

    /**
     * Run on the region owning an entity, now if this thread already owns it.
     *
     * Off Folia the ownership check is always true, so this is a direct call.
     */
    private inline fun onEntity(entity: Entity, crossinline block: () -> Unit) {
        if (isOwnedByCurrentRegion(entity)) {
            block()
        } else {
            ecoPlugin.scheduler.onEntity(entity).run { block() }
        }
    }
}
