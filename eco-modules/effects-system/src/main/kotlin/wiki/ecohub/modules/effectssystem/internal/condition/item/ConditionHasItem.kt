package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.rules.condition.ItemCondition

/**
 * Passes when the player has the specified item in their inventory.
 *
 * Registered as the `has_item` condition. Reads `items` (or `item`).
 */
object ConditionHasItem : ItemCondition("has_item") {
    override val description = "Passes when the player has the specified item in their inventory."
    override val categories = setOf("inventory")

    override fun getItems(entity: LivingEntity): Collection<ItemStack?> {
        if (entity is Player) {
            return entity.inventory.contents.toList()
        }

        return listOf(
            entity.getEquippedItem(EquipmentSlot.HEAD),
            entity.getEquippedItem(EquipmentSlot.CHEST),
            entity.getEquippedItem(EquipmentSlot.LEGS),
            entity.getEquippedItem(EquipmentSlot.FEET),
            entity.getEquippedItem(EquipmentSlot.HAND),
            entity.getEquippedItem(EquipmentSlot.OFF_HAND)
        )
    }
}
