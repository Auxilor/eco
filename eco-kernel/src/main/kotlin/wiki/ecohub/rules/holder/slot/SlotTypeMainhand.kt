package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.item.isEcoEmpty

/**
 * The `mainhand` slot type, the held hotbar slot.
 */
object SlotTypeMainhand : SlotType("mainhand") {
    override fun addToSlot(player: Player, item: ItemStack): Boolean {
        if (!player.inventory.getItem(EquipmentSlot.HAND).isEcoEmpty) {
            return false
        }

        player.inventory.setItem(player.inventory.heldItemSlot, item)
        return true
    }

    override fun getItems(entity: LivingEntity): List<ItemStack> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.HAND))

    override fun getItemSlots(player: Player): List<Int> = listOf(player.inventory.heldItemSlot)
}
