package wiki.ecohub.game.entity

import org.bukkit.NamespacedKey
import org.bukkit.attribute.AttributeModifier
import org.bukkit.inventory.EquipmentSlotGroup

/**
 * An attribute modifier with the namespaced [key], or null if [key] or [slotGroup] is invalid.
 *
 * @param key The namespaced key as a string, which is lowercased before parsing.
 * @param amount The amount the modifier applies.
 * @param operation How the amount is applied.
 * @param slotGroup The equipment slots it applies in, such as `any`, `mainhand` or `armor`.
 */
fun attributeModifierOrNull(
    key: String,
    amount: Double,
    operation: AttributeModifier.Operation,
    slotGroup: String = "any"
): AttributeModifier? {
    val namespacedKey = NamespacedKey.fromString(key.lowercase()) ?: return null
    val group = EquipmentSlotGroup.getByName(slotGroup) ?: return null
    return AttributeModifier(namespacedKey, amount, operation, group)
}
