package wiki.ecohub.modules.effectssystem.internal.effect.item.durability

import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.effect.DamageItemEffect
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Applies durability damage to the triggering item.
 *
 * Reads `damage`.
 */
object EffectDamageItem : DamageItemEffect("damage_item") {
    override val description = "Applies durability damage to the triggering item."
    override val categories = setOf("inventory")

    override val isPermanent = false

    override fun getItems(data: TriggerData): List<ItemStack> = listOfNotNull(data.foundItem)
}
