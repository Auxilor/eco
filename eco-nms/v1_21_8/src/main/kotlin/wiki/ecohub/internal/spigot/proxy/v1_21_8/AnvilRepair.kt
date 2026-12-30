package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.nms.item.AnvilRepairProxy
import wiki.ecohub.core.nms.item.UnitRepair
import wiki.ecohub.internal.spigot.proxy.common.item.Repairing

/**
 * This version's [AnvilRepairProxy], delegating to the shared anvil repair logic.
 */
class AnvilRepair : AnvilRepairProxy {
    override fun unitRepair(item: ItemStack, repairMaterial: ItemStack): UnitRepair? =
        Repairing.unitRepair(item, repairMaterial)

    override fun combineRepair(item: ItemStack, sacrifice: ItemStack): Int? =
        Repairing.combineRepair(item, sacrifice)
}
