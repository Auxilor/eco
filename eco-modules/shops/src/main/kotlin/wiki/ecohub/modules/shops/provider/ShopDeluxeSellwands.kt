package wiki.ecohub.modules.shops.provider

import dev.norska.dsw.api.DeluxeSellwandSellEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import wiki.ecohub.core.price.PriceEconomy
import wiki.ecohub.core.event.ShopSellEvent
import wiki.ecohub.provider.economy.ShopProvider

/**
 * Shop provider for DeluxeSellwands.
 *
 * Only fires sell events; it cannot price or check items.
 */
class ShopDeluxeSellwands : ShopProvider {
    override fun getListeners(): Collection<Listener> = listOf(DeluxeSellwandsSellEventListeners)

    /**
     * Turns DeluxeSellwands sales into eco sell events.
     */
    object DeluxeSellwandsSellEventListeners : Listener {
        /**
         * Fire a [ShopSellEvent] for a sellwand sale and apply the resulting value and multiplier to the money paid.
         *
         * @param event The sellwand sell event.
         */
        @EventHandler
        fun shopEventToEcoEvent(event: DeluxeSellwandSellEvent) {
            if (event.isCancelled) {
                return
            }

            val ecoEvent = ShopSellEvent(event.player, PriceEconomy(event.money), null)
            Bukkit.getPluginManager().callEvent(ecoEvent)
            event.money = ecoEvent.value.getValue(event.player) * ecoEvent.multiplier
        }
    }
}
