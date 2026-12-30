package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.rules.condition.ItemCondition

/**
 * Passes when the entity is holding a matching item in their off hand.
 *
 * Registered as the `in_offhand` condition. Reads `items` (or `item`).
 */
object ConditionInOffhand : ItemCondition("in_offhand") {
    override val description = "Passes when the entity is holding a matching item in their off hand."

    override val categories = setOf("inventory")

    override fun getItems(entity: LivingEntity): Collection<ItemStack?> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.OFF_HAND))
}
