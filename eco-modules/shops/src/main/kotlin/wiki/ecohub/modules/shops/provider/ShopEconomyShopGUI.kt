package wiki.ecohub.modules.shops.provider

import me.gypopo.economyshopgui.api.EconomyShopGUIHook
import me.gypopo.economyshopgui.api.events.PreTransactionEvent
import me.gypopo.economyshopgui.util.Transaction
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceEconomy
import wiki.ecohub.core.price.PriceFree
import wiki.ecohub.core.event.ShopSellEvent
import wiki.ecohub.provider.economy.ShopProvider

/**
 * Shop provider for EconomyShopGUI.
 *
 * Prices items by their EconomyShopGUI sell price; items not in any shop are free and unsellable.
 */
class ShopEconomyShopGUI : ShopProvider {
    override fun getListeners(): Collection<Listener> = listOf(EconomyShopGUISellEventListeners)

    override fun getUnitValue(itemStack: ItemStack, player: Player): Price {
        val shopItem = EconomyShopGUIHook.getShopItem(itemStack) ?: return PriceFree()

        return PriceEconomy(
            EconomyShopGUIHook.getItemSellPrice(shopItem, itemStack.clone().apply {
                amount = 1
            }, player)
        )
    }

    override fun isSellable(itemStack: ItemStack, player: Player): Boolean {
        val shopItem = EconomyShopGUIHook.getShopItem(itemStack) ?: return false
        return EconomyShopGUIHook.getItemSellPrice(shopItem, itemStack, player) > 0
    }

    /**
     * Turns EconomyShopGUI sales into eco sell events.
     */
    object EconomyShopGUISellEventListeners : Listener {
        /**
         * Fire a [ShopSellEvent] for each item in a sale and set the transaction price to the total of the results.
         *
         * Ignores buy transactions and cancelled events.
         *
         * @param event The pre-transaction event.
         */
        @EventHandler
        fun shopEventToEcoEvent(event: PreTransactionEvent) {
            if (!event.transactionType.mode.equals(Transaction.Mode.SELL.name, true)) {
                return
            }

            if (event.isCancelled) {
                return
            }

            val prices = event.items ?: mapOf(event.shopItem to event.amount)

            var total = 0.0

            for ((shopItem, amount) in prices) {
                val price = EconomyShopGUIHook.getItemSellPrice(shopItem, shopItem.itemToGive
                    .apply { this.amount = amount }, event.player)
                val ecoEvent = ShopSellEvent(event.player, PriceEconomy(price), shopItem.itemToGive
                    .apply { this.amount = amount })
                Bukkit.getPluginManager().callEvent(ecoEvent)
                total += ecoEvent.value.getValue(event.player) * ecoEvent.multiplier
            }

            event.price = total
        }
    }
}
