package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.item.isEcoEmpty

private const val LEGGINGS_SLOT = 37

/**
 * The `leggings` slot type, inventory slot 37.
 */
object SlotTypeLeggings : SlotType("leggings") {
    override fun addToSlot(player: Player, item: ItemStack): Boolean {
        if (!player.inventory.getItem(EquipmentSlot.LEGS).isEcoEmpty) {
            return false
        }

        player.inventory.setItem(EquipmentSlot.LEGS, item)

        return true
    }

    override fun getItems(entity: LivingEntity): List<ItemStack> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.LEGS))

    override fun getItemSlots(player: Player): List<Int> = listOf(LEGGINGS_SLOT)
}
