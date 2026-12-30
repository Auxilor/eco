package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.rules.condition.ItemCondition

/**
 * Passes when the entity is wearing the specified leggings.
 *
 * Registered as the `wearing_leggings` condition. Reads `items` (or `item`).
 */
object ConditionWearingLeggings : ItemCondition("wearing_leggings") {
    override val description = "Passes when the entity is wearing the specified leggings."
    override val categories = setOf("inventory")

    override fun getItems(entity: LivingEntity): Collection<ItemStack?> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.LEGS))
}
