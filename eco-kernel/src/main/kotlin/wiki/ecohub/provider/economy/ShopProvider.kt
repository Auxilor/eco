package wiki.ecohub.provider.economy

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFree
import wiki.ecohub.core.event.ShopSellEvent
import wiki.ecohub.provider.ServicedProvider

/**
 * Wrapper interface for shop providers.
 *
 * Implemented for shop plugins such as ShopGUIPlus, EconomyShopGUI, ExcellentShop, zShop, and
 * DeluxeSellwands, so that eco can query item sell values. To hook a shop plugin's own sell event
 * into [ShopSellEvent], return a listener that adapts it from [getListeners].
 *
 * @see ExternalShopService
 */
interface ShopProvider : ServicedProvider<ShopProvider> {
    /**
     * Register eco's item provider with the shop plugin, so that eco items can be used in its
     * configs.
     */
    fun registerEcoProvider() {
    }

    /**
     * Get if an item is sellable for a player.
     *
     * @param itemStack The item.
     * @param player    The player.
     * @return If sellable. False unless overridden.
     */
    fun isSellable(
        itemStack: ItemStack,
        player: Player
    ): Boolean = false

    /**
     * Get the value of one of an item for a player.
     *
     * For example, if you pass in a stack, it will only return the value of **one** item, not the full stack.
     *
     * @param itemStack The item.
     * @param player    The player.
     * @return The price. A [PriceFree] unless overridden.
     */
    fun getUnitValue(
        itemStack: ItemStack,
        player: Player
    ): Price = PriceFree()

    /**
     * Get the price of an item.
     *
     * @param itemStack The item.
     * @return The price. Always 0 unless overridden, since prices depend on the player.
     */
    @Deprecated("Use getUnitValue(ItemStack, Player) instead.")
    // Do nothing unless overridden.
    fun getPrice(itemStack: ItemStack): Double = 0.0

    /**
     * Get the price of an item.
     *
     * @param itemStack The item.
     * @param player    The player.
     * @return The unit price, resolved for the player.
     */
    @Deprecated("Use getUnitValue(ItemStack, Player) instead.")
    fun getPrice(
        itemStack: ItemStack,
        player: Player
    ): Double = getUnitValue(itemStack, player).getValue(player)

    override val service get() = ExternalShopService
}
