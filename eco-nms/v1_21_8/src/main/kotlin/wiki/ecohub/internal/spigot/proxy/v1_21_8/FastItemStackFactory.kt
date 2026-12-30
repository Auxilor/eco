package wiki.ecohub.internal.spigot.proxy.v1_21_8

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.nms.item.FastItemStackFactoryProxy
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.internal.spigot.proxy.common.item.EcoFastItemStack

/**
 * This version's [FastItemStackFactoryProxy], creating [EcoFastItemStack]s.
 */
class FastItemStackFactory : FastItemStackFactoryProxy {
    override fun create(itemStack: ItemStack): FastItemStack = EcoFastItemStack(itemStack)
}
