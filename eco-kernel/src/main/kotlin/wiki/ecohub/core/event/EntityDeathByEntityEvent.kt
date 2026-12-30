package wiki.ecohub.core.event

import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.inventory.ItemStack

/**
 * Event called when an entity is killed by another entity.
 *
 * Not sure why bridge doesn't have this event normally.
 *
 * It is called from an [EntityDeathEvent] when the victim was recently damaged by
 * another entity, so it is not called for deaths with no entity responsible (fall damage,
 * fire, etc.).
 *
 * The event is not cancellable, as the entity has already died. To modify the outcome,
 * mutate the list returned by [drops] or use [deathEvent].
 *
 * @property victim     The killed entity.
 * @property killer     The killer.
 * @property drops      The item drops.
 * @property xp         The amount of xp to drop.
 * @property deathEvent The associated [EntityDeathEvent].
 */
open class EntityDeathByEntityEvent(
    /**
     * The [LivingEntity] killed.
     */
    val victim: LivingEntity,
    /**
     * The [Entity] that killed.
     */
    val killer: Entity,
    /**
     * The drops.
     *
     * This is the live drop list of the backing [EntityDeathEvent], so modifying it
     * modifies what the entity actually drops.
     */
    val drops: MutableList<ItemStack>,
    /**
     * The experience dropped.
     *
     * This is a snapshot taken when the event was created; to change the dropped experience,
     * use [deathEvent].
     */
    val xp: Int,
    /**
     * The death event that caused this event.
     */
    val deathEvent: EntityDeathEvent
) : Event() {
    /**
     * Internal bukkit.
     *
     * @return Get the handlers.
     */
    override fun getHandlers(): HandlerList = HANDLERS

    /**
     * Static members of [EntityDeathByEntityEvent].
     */
    companion object {
        /**
         * Internal, for bukkit.
         */
        private val HANDLERS = HandlerList()

        /**
         * Internal bukkit.
         *
         * @return The handlers.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
