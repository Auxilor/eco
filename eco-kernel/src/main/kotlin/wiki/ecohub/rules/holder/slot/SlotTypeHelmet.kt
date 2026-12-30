package wiki.ecohub.rules.holder.slot

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.item.isEcoEmpty

private const val HELMET_SLOT = 39

/**
 * The `helmet` slot type, inventory slot 39.
 */
object SlotTypeHelmet : SlotType("helmet") {
    override fun addToSlot(player: Player, item: ItemStack): Boolean {
        if (!player.inventory.getItem(EquipmentSlot.HEAD).isEcoEmpty) {
            return false
        }

        player.inventory.setItem(EquipmentSlot.HEAD, item)

        return true
    }

    override fun getItems(entity: LivingEntity): List<ItemStack> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.HEAD))

    override fun getItemSlots(player: Player): List<Int> = listOf(HELMET_SLOT)
}
