package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.item.isEcoEmpty

private const val BOOTS_SLOT = 36

/**
 * The `boots` slot type, inventory slot 36.
 */
object SlotTypeBoots : SlotType("boots") {
    override fun addToSlot(player: Player, item: ItemStack): Boolean {
        if (!player.inventory.getItem(EquipmentSlot.FEET).isEcoEmpty) {
            return false
        }

        player.inventory.setItem(EquipmentSlot.FEET, item)

        return true
    }

    override fun getItems(entity: LivingEntity): List<ItemStack> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.FEET))

    override fun getItemSlots(player: Player): List<Int> = listOf(BOOTS_SLOT)
}
