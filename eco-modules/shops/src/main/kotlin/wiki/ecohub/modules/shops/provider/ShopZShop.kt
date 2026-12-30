package wiki.ecohub.modules.shops.provider

import fr.maxlego08.shop.api.events.ZShopSellEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import wiki.ecohub.core.price.PriceEconomy
import wiki.ecohub.core.event.ShopSellEvent
import wiki.ecohub.provider.economy.ShopProvider

/**
 * Shop provider for zShop.
 *
 * Only fires sell events; it cannot price or check items.
 */
class ShopZShop : ShopProvider {
    override fun getListeners(): Collection<Listener> = listOf(ZShopSellEventListeners)

    /**
     * Turns zShop sales into eco sell events.
     */
    object ZShopSellEventListeners : Listener {
        /**
         * Fire a [ShopSellEvent] for a sale and apply the resulting value and multiplier to the price.
         *
         * @param event The sell event.
         */
        @EventHandler
        fun shopEventToEcoEvent(event: ZShopSellEvent) {
            if (event.isCancelled) {
                return
            }

            val ecoEvent = ShopSellEvent(event.player, PriceEconomy(event.price), event.button.itemStack)
            Bukkit.getPluginManager().callEvent(ecoEvent)
            event.price = ecoEvent.value.getValue(event.player) * ecoEvent.multiplier
        }
    }
}
