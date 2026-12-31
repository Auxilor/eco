package wiki.ecohub.modules.economy.price

import me.qKing12.RoyaleEconomy.MultiCurrency.Currency
import org.bukkit.entity.Player
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Price factory for a RoyaleEconomy currency, named after the currency ID in lower case.
 *
 * @param currency The currency prices are paid in.
 */
@LookupKey("<currency_id>", name = "RoyaleEconomy", description = "The currency ID in lower case.")
class PriceFactoryRoyaleEconomy(private val currency: Currency) : PriceFactory {

    override fun getNames(): List<String> = listOf(currency.currencyId.lowercase())

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price = PriceRoyaleEconomy(currency, baseContext) { function.get(it) }

    private class PriceRoyaleEconomy(
        private val currency: Currency,
        private val baseContext: PlaceholderContext,
        private val function: (PlaceholderContext) -> Double
    ) : Price {
        private val multipliers = ConcurrentHashMap<UUID, Double>()

        override fun getIdentifier(): String = "eco:royale-economy:${currency.currencyId.lowercase()}"

        override fun canAfford(player: Player, multiplier: Double): Boolean = currency.getAmount(player.uniqueId.toString()) >= getValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) {
            currency.removeAmount(player.uniqueId.toString(), getValue(player, multiplier))
        }

        override fun giveTo(player: Player, multiplier: Double) {
            currency.addAmount(player.uniqueId.toString(), getValue(player, multiplier))
        }

        override fun getValue(player: Player, multiplier: Double): Double = function(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player.uniqueId] = multiplier
        }
    }

}
