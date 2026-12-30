package wiki.ecohub.modules.shops.provider

import net.brcdev.shopgui.ShopGuiPlusApi
import net.brcdev.shopgui.event.ShopPreTransactionEvent
import net.brcdev.shopgui.provider.item.ItemProvider
import net.brcdev.shopgui.shop.ShopManager
import org.bukkit.Bukkit
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceEconomy
import wiki.ecohub.core.event.ShopSellEvent
import wiki.ecohub.game.item.Items
import wiki.ecohub.provider.economy.ShopProvider

/**
 * Shop provider for ShopGUIPlus.
 *
 * Prices items by their ShopGUIPlus sell price, and registers the `eco` item provider so shops can list eco items.
 */
class ShopShopGuiPlus : ShopProvider {
    override fun registerEcoProvider() {
        ShopGuiPlusApi.registerItemProvider(EcoShopGuiPlusProvider())
    }

    override fun getListeners(): Collection<Listener> = listOf(ShopGuiPlusSellEventListeners)

    override fun getUnitValue(itemStack: ItemStack, player: Player): Price {
        return PriceEconomy(
            ShopGuiPlusApi.getItemStackPriceSell(player, itemStack.clone().apply {
                amount = 1
            })
        )
    }

    override fun isSellable(itemStack: ItemStack, player: Player): Boolean = ShopGuiPlusApi.getItemStackPriceSell(player, itemStack) > 0

    /**
     * ShopGUIPlus item provider for eco items, read from the `eco` key of a shop item config.
     *
     * Two items match when they are the same eco custom item.
     */
    class EcoShopGuiPlusProvider : ItemProvider("eco") {
        override fun isValidItem(itemStack: ItemStack?): Boolean {
            itemStack ?: return false

            return Items.isCustomItem(itemStack)
        }

        override fun loadItem(configurationSection: ConfigurationSection): ItemStack? {
            val id = configurationSection.getString("eco")
            return id?.let { Items.lookup(it).getItem() }
        }

        override fun compare(itemStack1: ItemStack, itemStack2: ItemStack): Boolean = Items.getCustomItem(itemStack1)?.getKey() == Items.getCustomItem(itemStack2)?.getKey()
    }

    /**
     * Turns ShopGUIPlus sales into eco sell events.
     */
    object ShopGuiPlusSellEventListeners : Listener {
        /**
         * Fire a [ShopSellEvent] for a sale and apply the resulting value and multiplier to the price.
         *
         * Ignores buy transactions and cancelled events.
         *
         * @param event The pre-transaction event.
         */
        @EventHandler
        fun shopEventToEcoEvent(event: ShopPreTransactionEvent) {
            if (event.isCancelled) {
                return
            }

            if (event.shopAction == ShopManager.ShopAction.BUY) {
                return
            }

            val ecoEvent = ShopSellEvent(event.player, PriceEconomy(event.price), event.shopItem.item)
            Bukkit.getPluginManager().callEvent(ecoEvent)
            event.price = ecoEvent.value.getValue(event.player) * ecoEvent.multiplier
        }
    }
}
