package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.item.isEcoEmpty

private const val CHESTPLATE_SLOT = 38

/**
 * The `chestplate` slot type, inventory slot 38.
 */
object SlotTypeChestplate : SlotType("chestplate") {
    override fun addToSlot(player: Player, item: ItemStack): Boolean {
        if (!player.inventory.getItem(EquipmentSlot.CHEST).isEcoEmpty) {
            return false
        }

        player.inventory.setItem(EquipmentSlot.CHEST, item)

        return true
    }

    override fun getItems(entity: LivingEntity): List<ItemStack> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.CHEST))

    override fun getItemSlots(player: Player): List<Int> = listOf(CHESTPLATE_SLOT)
}
