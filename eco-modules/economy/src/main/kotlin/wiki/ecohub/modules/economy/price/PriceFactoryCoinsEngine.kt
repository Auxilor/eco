package wiki.ecohub.modules.economy.price

import org.bukkit.entity.Player
import su.nightexpress.excellenteconomy.api.ExcellentEconomyAPI
import su.nightexpress.excellenteconomy.api.currency.ExcellentCurrency
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Price factory for a CoinsEngine currency, named after the currency ID in lower case.
 *
 * @param api The CoinsEngine economy API.
 * @param currency The currency prices are paid in.
 */
class PriceFactoryCoinsEngine(
    private val api: ExcellentEconomyAPI,
    private val currency: ExcellentCurrency
) : PriceFactory {

    override fun getNames(): List<String> = listOf(currency.id.lowercase())

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price = PriceCoinsEngine(api, currency, baseContext) { function.get(it) }

    private class PriceCoinsEngine(
        private val api: ExcellentEconomyAPI,
        private val currency: ExcellentCurrency,
        private val baseContext: PlaceholderContext,
        private val function: (PlaceholderContext) -> Double
    ) : Price {
        private val multipliers = ConcurrentHashMap<UUID, Double>()

        /** Saved in EcoShop sell totals under the class name from before the package was renamed. */
        override fun getIdentifier(): String = "com.willfp.eco.internal.spigot.integrations.price.PriceFactoryCoinsEngine\$PriceCoinsEngine"

        override fun canAfford(player: Player, multiplier: Double): Boolean = api.getBalance(player, currency) >= getValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) {
            api.withdraw(player, currency, getValue(player, multiplier))
        }

        override fun giveTo(player: Player, multiplier: Double) {
            api.deposit(player, currency, getValue(player, multiplier))
        }

        override fun getValue(player: Player, multiplier: Double): Double = function(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player.uniqueId] = multiplier
        }
    }
}
