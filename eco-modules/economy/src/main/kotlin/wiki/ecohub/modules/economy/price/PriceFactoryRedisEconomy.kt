package wiki.ecohub.modules.economy.price

import dev.unnm3d.rediseconomy.currency.Currency
import org.bukkit.entity.Player
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Price factory for a RedisEconomy currency, named after the currency name in lower case.
 *
 * @param currency The currency prices are paid in.
 */
@LookupKey("<currency_name>", name = "RedisEconomy", description = "The currency name in lower case.")
class PriceFactoryRedisEconomy(private val currency: Currency) : PriceFactory {
    override fun getNames(): List<String> = listOf(currency.currencyName.lowercase())

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price = PriceRedisEconomy(currency, baseContext) { function.get(it) }

    private class PriceRedisEconomy(
        private val currency: Currency,
        private val baseContext: PlaceholderContext,
        private val function: (PlaceholderContext) -> Double
    ) : Price {
        private val multipliers = ConcurrentHashMap<UUID, Double>()

        override fun getIdentifier(): String = "eco:redis-economy:${currency.currencyName.lowercase()}"

        override fun canAfford(player: Player, multiplier: Double): Boolean = currency.getBalance(player) >= getValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) {
            currency.withdrawPlayer(player, getValue(player, multiplier))
        }

        override fun giveTo(player: Player, multiplier: Double) {
            currency.depositPlayer(player, getValue(player, multiplier))
        }

        override fun getValue(player: Player, multiplier: Double): Double = function(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player.uniqueId] = multiplier
        }
    }
}
