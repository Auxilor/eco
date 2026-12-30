package wiki.ecohub.modules.effectssystem.internal.effect.item.durability

import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.rules.effect.DamageItemEffect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Applies durability damage to the item in the victim's main hand.
 *
 * Reads `damage`.
 */
object EffectDamageMainhand : DamageItemEffect("damage_mainhand") {
    override val description = "Applies durability damage to the item in the victim's main hand."
    override val categories = setOf("combat", "inventory")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override fun getItems(data: TriggerData): List<ItemStack> = listOfNotNull(data.victim?.getEquippedItem(EquipmentSlot.HAND))
}
