package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.rules.condition.ItemCondition

/**
 * Passes when the entity is holding a matching item in their main hand.
 *
 * Registered as the `in_mainhand` condition. Reads `items` (or `item`).
 */
object ConditionInMainhand : ItemCondition("in_mainhand") {
    override val description = "Passes when the entity is holding a matching item in their main hand."

    override val categories = setOf("inventory")

    override fun getItems(entity: LivingEntity): Collection<ItemStack?> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.HAND))
}
