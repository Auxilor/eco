package wiki.ecohub.internal.spigot.proxy.v1_21_8.packet

import net.minecraft.core.component.DataComponentExactPredicate
import net.minecraft.core.component.DataComponentMap
import net.minecraft.world.item.trading.ItemCost
import net.minecraft.world.item.ItemStack as NMSItemStack

/**
 * An [ItemCost] for [count] of [itemStack]'s item that matches only items with exactly [components].
 */
internal fun exactItemCost(itemStack: NMSItemStack, count: Int, components: DataComponentMap): ItemCost =
    ItemCost(itemStack.itemHolder, count, DataComponentExactPredicate.allOf(components), itemStack)
