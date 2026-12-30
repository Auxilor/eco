package wiki.ecohub.internal.spigot.proxy.common.item

import net.minecraft.world.item.ItemStack

/**
 * If [material] can repair this item in an anvil.
 *
 * 1.21.1 copy: repair materials are checked on the item, not the stack, on this version.
 */
fun ItemStack.isRepairableWith(material: ItemStack): Boolean = item.isValidRepairItem(this, material)
