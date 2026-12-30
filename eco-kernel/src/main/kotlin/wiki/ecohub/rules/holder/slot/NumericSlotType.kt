package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.isEcoEmpty

/**
 * A slot type for one numbered player inventory slot.
 *
 * Mobs have no numbered slots, so it never has items for them.
 *
 * @param slot The inventory slot index.
 */
class NumericSlotType(
    private val slot: Int
) : SlotType(slot.toString()) {
    private val slotList = listOf(slot)

    override fun addToSlot(player: Player, item: ItemStack): Boolean {
        if (slot !in 0 until player.inventory.size || !player.inventory.getItem(slot).isEcoEmpty) {
            return false
        }

        player.inventory.setItem(slot, item)
        return true
    }

    override fun getItems(entity: LivingEntity): List<ItemStack> {
        return if (entity is Player && slot in 0 until entity.inventory.size) {
            listOfNotNull(entity.inventory.getItem(slot))
        } else {
            emptyList()
        }
    }

    override fun getItemSlots(player: Player): List<Int> = slotList
}
