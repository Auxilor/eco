package wiki.ecohub.internal.spigot.proxy.common.item

import net.minecraft.world.item.ItemStack

/**
 * If [material] can repair this item in an anvil.
 */
fun ItemStack.isRepairableWith(material: ItemStack): Boolean = isValidRepairItem(material)
