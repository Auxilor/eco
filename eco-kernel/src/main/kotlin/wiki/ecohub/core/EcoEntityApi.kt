package wiki.ecohub.core

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.entity.Entity
import org.bukkit.entity.Mob
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.util.Vector
import wiki.ecohub.data.pdc.ExtendedPersistentDataContainer
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.ai.EntityController
import wiki.ecohub.provider.hologram.Hologram
import wiki.ecohub.provider.hologram.HologramOptions

/**
 * Creates and controls entities.
 */
interface EcoEntityApi {
    /**
     * Create a Drop Queue.
     *
     * @param player The player.
     * @return The drop queue.
     */
    fun createDropQueue(player: Player): DropQueue

    /**
     * Create dummy entity - never spawned, exists purely in code.
     *
     * On Folia, the calling thread must own the region containing the location. Call this
     * from inside a task scheduled on that region.
     *
     * @param location The location.
     * @return The entity.
     */
    fun createDummyEntity(location: Location): Entity

    /**
     * Create a hologram.
     *
     * On Folia, the calling thread must own the region containing the location. Call this
     * from inside a task scheduled on that region.
     *
     * @param location The location.
     * @param options  The hologram options.
     * @return The hologram.
     */
    fun createHologram(location: Location, options: HologramOptions): Hologram

    /**
     * Create controlled entity from a mob.
     *
     * On Folia, the calling thread must own the region containing the entity, and so must
     * every later call on the returned controller: it mutates the entity's AI goals.
     *
     * @param T The mob type.
     * @param mob The mob.
     * @return The controlled entity.
     */
    fun <T : Mob> createEntityController(mob: T): EntityController<T>

    /**
     * Adapt base PDC to extended PDC.
     *
     * @param container The container.
     * @return The extended container.
     */
    fun adaptPdc(container: PersistentDataContainer): ExtendedPersistentDataContainer

    /**
     * Create new PDC.
     *
     * @return The container.
     */
    fun newPdc(): PersistentDataContainer

    /**
     * Get if the thread calling this owns the region containing a location.
     *
     * Always true off Folia, where there is one thread and it owns everything. On Folia,
     * a task may only read or write blocks and entities in a region it owns, so this is
     * how code decides whether it can act now or must be scheduled.
     *
     * @param location The location.
     * @return If the current thread owns the region.
     */
    fun isOwnedByCurrentRegion(location: Location): Boolean

    /**
     * Get if the thread calling this owns the region containing an entity.
     *
     * @param entity The entity.
     * @return If the current thread owns the region.
     */
    fun isOwnedByCurrentRegion(entity: Entity): Boolean

    /**
     * Gives the player the amount of experience specified.
     *
     * @param player       The player.
     * @param amount       The amount.
     * @param applyMending Mend players items with mending, with same behavior as picking up orbs.
     */
    fun giveExpAndApplyMending(
        player: Player,
        amount: Int,
        applyMending: Boolean
    )

    /**
     * Run the vanilla use of a held item against a block face, skipping the clicked block's own use.
     *
     * @param player          The player.
     * @param hand            The hand holding the item.
     * @param block           The clicked block.
     * @param face            The clicked face.
     * @param clickedPosition The clicked position relative to the block, or null for the face centre.
     * @return If the item use did something.
     */
    fun useItemOn(
        player: Player,
        hand: EquipmentSlot,
        block: Block,
        face: BlockFace,
        clickedPosition: Vector?
    ): Boolean
}
