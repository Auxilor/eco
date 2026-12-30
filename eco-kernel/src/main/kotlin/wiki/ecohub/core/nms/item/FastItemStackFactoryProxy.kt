package wiki.ecohub.core.nms.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.FastItemStack

/**
 * Proxy for creating [FastItemStack]s.
 */
interface FastItemStackFactoryProxy {
    /**
     * Wrap an item in a [FastItemStack].
     *
     * @param itemStack The item.
     * @return The fast item.
     */
    fun create(itemStack: ItemStack): FastItemStack
}
