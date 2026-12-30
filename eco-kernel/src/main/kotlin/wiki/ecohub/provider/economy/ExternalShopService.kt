package wiki.ecohub.provider.economy

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFree
import wiki.ecohub.provider.ExternalProviderService

/**
 * Queries [ShopProvider]s.
 *
 * Sellability is checked against every provider, but item values are taken from a single one.
 * If there are no providers, nothing is sellable and every item is free.
 */
object ExternalShopService : ExternalProviderService<ShopProvider>() {
    /**
     * Register eco's item provider with every provider.
     */
    fun registerEcoProvider() {
        providers.forEachSafely { it.registerEcoProvider() }
    }

    /**
     * Get if an item is sellable for a player.
     *
     * @param itemStack The item, or null.
     * @param player    The player.
     * @return If sellable. False if the item is null.
     */
    fun isSellable(itemStack: ItemStack?, player: Player): Boolean {
        if (itemStack == null) {
            return false
        }

        return providers.anySafely { it.isSellable(itemStack, player) }
    }

    /**
     * Get the value of one of an item for a player.
     *
     * For example, if you pass in a stack, it will only return the value of **one** item, not the full stack.
     *
     * @param itemStack The item, or null.
     * @param player    The player.
     * @return The price. A [PriceFree] if the item is null or there is no provider.
     */
    fun getUnitValue(itemStack: ItemStack?, player: Player): Price {
        if (itemStack == null) {
            return PriceFree()
        }

        return providers.firstSafely({ it.getUnitValue(itemStack, player) }, PriceFree())
    }
}
