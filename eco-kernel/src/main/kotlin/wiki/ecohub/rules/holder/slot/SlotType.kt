package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.registry.KRegistrable

/**
 * A slot that items providing holders can be in, such as `mainhand` or `armor`.
 *
 * @property id The slot type ID.
 */
abstract class SlotType(
    override val id: String
) : KRegistrable {
    /**
     * Add to the slot, returning if it was successful.
     */
    abstract fun addToSlot(player: Player, item: ItemStack): Boolean

    /**
     * Get the items in the slot.
     */
    abstract fun getItems(entity: LivingEntity): List<ItemStack>

    /**
     * Exists for backwards compatibility.
     */
    fun getItems(player: Player) = getItems(player as LivingEntity)

    /**
     * Check if this is or contains a certain [slotType] for compatibility with [CombinedSlotType].
     */
    open fun isOrContains(slotType: SlotType): Boolean =
        this == slotType

    /**
     * Get the slots that this slot type uses.
     */
    abstract fun getItemSlots(player: Player): List<Int>

    override fun equals(other: Any?): Boolean = other is SlotType && other.id == this.id

    override fun hashCode(): Int = id.hashCode()
}
