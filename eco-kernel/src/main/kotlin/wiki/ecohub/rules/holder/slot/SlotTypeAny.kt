package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.getEquippedItem

private const val LAST_SLOT = 45

/**
 * The `any` slot type: the whole inventory for players, or all equipment for mobs.
 *
 * Adding to it gives the item to the player, dropping it if it does not fit.
 */
object SlotTypeAny : CombinedSlotType("any") {
    override val types: List<SlotType>
        get() = SlotTypes.baseTypes

    override fun addToSlot(player: Player, item: ItemStack): Boolean {
        DropQueue(player)
            .addItem(item)
            .forceTelekinesis()
            .push()

        return true
    }

    override fun getItems(entity: LivingEntity): List<ItemStack> {
        return if (entity is Player) {
            entity.inventory.contents.filterNotNull()
        } else {
            listOfNotNull(
                entity.getEquippedItem(EquipmentSlot.HEAD),
                entity.getEquippedItem(EquipmentSlot.CHEST),
                entity.getEquippedItem(EquipmentSlot.LEGS),
                entity.getEquippedItem(EquipmentSlot.FEET),
                entity.getEquippedItem(EquipmentSlot.HAND),
                entity.getEquippedItem(EquipmentSlot.OFF_HAND)
            )
        }
    }

    override fun getItemSlots(player: Player): List<Int> = (0..LAST_SLOT).toList()

    override fun isOrContains(slotType: SlotType): Boolean = true
}
