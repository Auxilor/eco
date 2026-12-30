package wiki.ecohub.modules.shops

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.shops.provider.ShopDeluxeSellwands
import wiki.ecohub.modules.shops.provider.ShopEconomyShopGUI
import wiki.ecohub.modules.shops.provider.ShopExcellentShop
import wiki.ecohub.modules.shops.provider.ShopShopGuiPlus
import wiki.ecohub.modules.shops.provider.ShopZShop
import wiki.ecohub.provider.ExternalProviderLoader

/**
 * Shop integrations, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class ShopsModule(context: ExtensionContext) : Extension(context) {
    override fun handleEnable() {
        plugin.externalProviderManager.load(getIntegrationLoaders())
    }

    private fun getIntegrationLoaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("ShopGUIPlus") { ShopShopGuiPlus() },
        ExternalProviderLoader("zShop") { ShopZShop() },
        ExternalProviderLoader("DeluxeSellwands") { ShopDeluxeSellwands() },
        ExternalProviderLoader("EconomyShopGUI") { ShopEconomyShopGUI() },
        ExternalProviderLoader("EconomyShopGUI-Premium") { ShopEconomyShopGUI() },
        ExternalProviderLoader("ExcellentShop") { ShopExcellentShop() }
    )
}
