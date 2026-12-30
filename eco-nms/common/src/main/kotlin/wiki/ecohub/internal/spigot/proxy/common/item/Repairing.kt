package wiki.ecohub.internal.spigot.proxy.common.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.nms.item.UnitRepair
import wiki.ecohub.internal.spigot.proxy.common.asNMSStack
import kotlin.math.min

/**
 * Vanilla anvil repair math, read off the items themselves rather than reimplemented from their
 * material. Both the repair materials and the durability numbers come from the stack's components,
 * so an item with a custom `minecraft:max_damage` or `minecraft:repairable` behaves the way the
 * server (and a vanilla anvil) says it should.
 *
 * Mirrors `AnvilMenu#createResult`.
 */
object Repairing {
    /** Repairs a quarter of the item's max durability per unit, up to the units available. */
    fun unitRepair(item: ItemStack, repairMaterial: ItemStack): UnitRepair? {
        val stack = item.asNMSStack()

        if (!stack.isDamageableItem || !stack.isRepairableWith(repairMaterial.asNMSStack())) {
            return null
        }

        val perUnit = stack.maxDamage / 4
        var damage = stack.damageValue
        var units = 0

        var repaired = min(a = damage, b = perUnit)
        while (repaired > 0 && units < repairMaterial.amount) {
            damage -= repaired
            units++
            repaired = min(a = damage, b = perUnit)
        }

        return if (units == 0) null else UnitRepair(damage, units)
    }

    /** Merges the sacrifice's remaining durability into the item, plus vanilla's 12% bonus. */
    fun combineRepair(item: ItemStack, sacrifice: ItemStack): Int? {
        val stack = item.asNMSStack()

        if (!stack.isDamageableItem) {
            return null
        }

        val other = sacrifice.asNMSStack()
        val durability = stack.maxDamage - stack.damageValue +
                (other.maxDamage - other.damageValue) +
                stack.maxDamage * 12 / 100

        val damage = (stack.maxDamage - durability).coerceAtLeast(0)

        return if (damage < stack.damageValue) damage else null
    }
}
