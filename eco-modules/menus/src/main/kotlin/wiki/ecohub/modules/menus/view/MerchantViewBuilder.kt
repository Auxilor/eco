package wiki.ecohub.modules.menus.view

import org.bukkit.Bukkit
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.Merchant
import org.bukkit.inventory.view.builder.MerchantInventoryViewBuilder

/**
 * Server-software-agnostic wrapper around [MerchantInventoryViewBuilder].
 *
 * Opens a trading screen for a [Merchant], which does not have to be a villager -
 * a virtual merchant from [Bukkit.createMerchant] works too, so trades
 * can be offered without any entity existing.
 *
 * @param V The type of view created by this builder.
 * @see ViewBuilders.merchant
 */
interface MerchantViewBuilder<V : InventoryView> : ViewBuilder<V> {
    override fun title(title: String?): MerchantViewBuilder<V>

    override fun copy(): MerchantViewBuilder<V>

    /**
     * Set the merchant the view trades with.
     *
     * @param merchant The merchant.
     * @return This builder.
     */
    fun merchant(merchant: Merchant): MerchantViewBuilder<V>

    /**
     * Set whether the server should check that the player can reach the merchant.
     *
     * Has no effect on a virtual merchant.
     *
     * @param checkReachable Whether to check that the view is reachable.
     * @return This builder.
     */
    fun checkReachable(checkReachable: Boolean): MerchantViewBuilder<V>
}
