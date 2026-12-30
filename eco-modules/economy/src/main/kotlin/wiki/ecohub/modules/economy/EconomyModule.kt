package wiki.ecohub.modules.economy

import dev.unnm3d.rediseconomy.api.RedisEconomyAPI
import me.TechsCode.UltraEconomy.UltraEconomy
import me.qKing12.RoyaleEconomy.MultiCurrency.MultiCurrencyHandler
import net.milkbowl.vault.economy.Economy
import org.bukkit.Bukkit
import su.nightexpress.excellenteconomy.api.ExcellentEconomyAPI
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.economy.price.PriceFactoryCoinsEngine
import wiki.ecohub.modules.economy.price.PriceFactoryPlayerPoints
import wiki.ecohub.modules.economy.price.PriceFactoryRedisEconomy
import wiki.ecohub.modules.economy.price.PriceFactoryRoyaleEconomy
import wiki.ecohub.modules.economy.price.PriceFactoryUltraEconomy
import wiki.ecohub.modules.economy.vault.EconomyVault
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.economy.PriceFactoryProvider

/**
 * Economy and currency integrations, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class EconomyModule(context: ExtensionContext) : Extension(context) {
    override fun handleEnable() {
        plugin.externalProviderManager.load(getIntegrationLoaders())
    }

    private fun getIntegrationLoaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("Vault") {
            Bukkit.getServer().servicesManager.getRegistration(Economy::class.java)
                ?.let { registration -> EconomyVault(registration.provider) }
        },

        ExternalProviderLoader("UltraEconomy") {
            PriceFactoryProvider { UltraEconomy.getAPI().currencies.map(::PriceFactoryUltraEconomy) }
        },
        ExternalProviderLoader("PlayerPoints") {
            PriceFactoryProvider { listOf(PriceFactoryPlayerPoints()) }
        },
        ExternalProviderLoader("RoyaleEconomy") {
            PriceFactoryProvider { MultiCurrencyHandler.getCurrencies().orEmpty().map { PriceFactoryRoyaleEconomy(it) } }
        },
        ExternalProviderLoader("ExcellentEconomy") {
            PriceFactoryProvider {
                Bukkit.getServer().servicesManager.getRegistration(ExcellentEconomyAPI::class.java)
                    ?.run { provider.currencies.map { PriceFactoryCoinsEngine(provider, it) } }
                    .orEmpty()
            }
        },
        ExternalProviderLoader("RedisEconomy") {
            PriceFactoryProvider { RedisEconomyAPI.getAPI()?.currencies.orEmpty().map { PriceFactoryRedisEconomy(it) } }
        }
    )
}
