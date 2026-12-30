package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.item.isEcoEmpty

private const val OFFHAND_SLOT = 40

/**
 * The `offhand` slot type, inventory slot 40.
 */
object SlotTypeOffhand : SlotType("offhand") {
    /**
     * Implementation notes:
     * - `player.inventory.setItem(OFFHAND_SLOT, item)`: 40 is the offhand slot
     */
    override fun addToSlot(player: Player, item: ItemStack): Boolean {
        if (!player.inventory.getItem(EquipmentSlot.OFF_HAND).isEcoEmpty) {
            return false
        }

        player.inventory.setItem(OFFHAND_SLOT, item)
        return true
    }

    override fun getItems(entity: LivingEntity): List<ItemStack> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.OFF_HAND))

    override fun getItemSlots(player: Player): List<Int> = listOf(OFFHAND_SLOT)
}
