package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/**
 * A slot type made of other slot types, from a comma-separated slot ID such as `helmet,boots`.
 *
 * @property types The slot types combined.
 */
class CustomCombinedSlotType(
    override val types: List<SlotType>
) : CombinedSlotType("combined_" + types.hashCode().toUInt()) {
    override fun addToSlot(player: Player, item: ItemStack): Boolean = types.any { it.addToSlot(player, item) }

    override fun getItems(entity: LivingEntity): List<ItemStack> {
        val items = mutableSetOf<ItemStack>()

        return items.apply {
            types.flatMapTo(this) { it.getItems(entity) }
        }.toList()
    }

    override fun getItemSlots(player: Player): List<Int> {
        val items = mutableSetOf<Int>()

        return items.apply {
            types.flatMapTo(this) { it.getItemSlots(player) }
        }.toList()
    }

    override fun isOrContains(slotType: SlotType): Boolean {
        if (this == slotType) {
            return true
        }

        if (slotType is CustomCombinedSlotType) {
            return slotType.types.all { isOrContains(it) }
        }

        return types.contains(slotType)
    }
}
