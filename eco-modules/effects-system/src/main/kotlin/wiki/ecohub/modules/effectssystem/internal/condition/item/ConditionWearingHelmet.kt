package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.rules.condition.ItemCondition

/**
 * Passes when the entity is wearing the specified helmet.
 *
 * Registered as the `wearing_helmet` condition. Reads `items` (or `item`).
 */
object ConditionWearingHelmet : ItemCondition("wearing_helmet") {
    override val description = "Passes when the entity is wearing the specified helmet."
    override val categories = setOf("inventory")

    override fun getItems(entity: LivingEntity): Collection<ItemStack?> = listOfNotNull(entity.getEquippedItem(EquipmentSlot.HEAD))
}
