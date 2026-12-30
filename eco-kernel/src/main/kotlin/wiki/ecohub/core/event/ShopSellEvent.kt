package wiki.ecohub.core.event

import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceEconomy
import wiki.ecohub.provider.economy.ShopProvider

/**
 * Unified event for shop plugins to fire in order to have sell multipliers.
 *
 * Shop providers adapt their own plugin's sell event into this one, so that eco plugins can
 * modify the sell value or multiplier in a single place regardless of which shop plugin is
 * installed.
 *
 * @see ShopProvider
 *
 * @constructor Create new shop sell event.
 * @param who        The player.
 * @param price      The price.
 * @param item       The item, or null if the shop plugin does not expose it.
 * @param multiplier The multiplier.
 */
open class ShopSellEvent(
    who: Player,
    price: Price,
    item: ItemStack?,
    multiplier: Double
) : PlayerEvent(who) {
    /**
     * The sell value.
     *
     * This is the raw price; it does not have [multiplier] applied.
     */
    var value: Price = price

    /**
     * The item to be sold. Can be null for some plugins, so check [hasKnownItem] first!
     */
    val item: ItemStack? = item

    /**
     * The price multiplier.
     */
    var multiplier: Double = multiplier

    /**
     * Create new shop sell event.
     *
     * @param who   The player.
     * @param price The price, wrapped into a [PriceEconomy].
     * @param item  The item, or null if the shop plugin does not expose it.
     */
    @Deprecated("Use ShopSellEvent(Player, Price, ItemStack) instead.")
    constructor(
        who: Player,
        price: Double,
        item: ItemStack?
    ) : this(who, PriceEconomy(price), item)

    /**
     * Create new shop sell event with a multiplier of 1.
     *
     * @param who   The player.
     * @param price The price.
     * @param item  The item, or null if the shop plugin does not expose it.
     */
    constructor(
        who: Player,
        price: Price,
        item: ItemStack?
    ) : this(who, price, item, 1.0)

    /**
     * Get if the item is known. Some shop plugins are lacking this in their event,
     * so always check this before [item], as [item] may be null.
     *
     * @return If the item is known.
     */
    fun hasKnownItem(): Boolean = item != null

    /**
     * Get the price.
     *
     * @return The price, resolved for the player selling.
     */
    @Deprecated("Use getValue() instead.")
    fun getPrice(): Double = this.value.getValue(player)

    /**
     * Set the price.
     *
     * @param price The price, wrapped into a [PriceEconomy].
     */
    @Deprecated("Use setValue(Price) instead.")
    fun setPrice(price: Double) {
        this.value = PriceEconomy(price)
    }

    /**
     * Bukkit parity.
     *
     * @return The handlers.
     */
    override fun getHandlers(): HandlerList = HANDLER_LIST

    /**
     * Static members of [ShopSellEvent].
     */
    companion object {
        /**
         * The event handler list.
         */
        private val HANDLER_LIST = HandlerList()

        /**
         * Bukkit parity.
         *
         * @return The handlers.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLER_LIST
    }
}
