package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.rules.condition.ItemCondition

/**
 * Passes when the entity is wearing the specified chestplate.
 *
 * Registered as the `wearing_chestplate` condition. Reads `items` (or `item`).
 */
object ConditionWearingChestplate : ItemCondition("wearing_chestplate") {
    override val description = "Passes when the entity is wearing the specified chestplate."
    override val categories = setOf("inventory")

    override fun getItems(entity: LivingEntity): Collection<ItemStack?> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.CHEST))
}
