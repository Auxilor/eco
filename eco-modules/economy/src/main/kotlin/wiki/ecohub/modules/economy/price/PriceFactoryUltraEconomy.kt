package wiki.ecohub.modules.economy.price

import me.TechsCode.UltraEconomy.UltraEconomy
import me.TechsCode.UltraEconomy.objects.Account
import me.TechsCode.UltraEconomy.objects.Currency
import org.bukkit.entity.Player
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Price factory for an UltraEconomy currency, named after the currency name in lower case.
 *
 * Prices are paid from and given to the player's on-hand balance.
 *
 * @param currency The currency prices are paid in.
 */
class PriceFactoryUltraEconomy(private val currency: Currency) : PriceFactory {
    override fun getNames(): List<String> = listOf(currency.name.lowercase())

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price = PriceUltraEconomy(currency, baseContext) { function.get(it) }

    private class PriceUltraEconomy(
        private val currency: Currency,
        private val baseContext: PlaceholderContext,
        private val function: (PlaceholderContext) -> Double
    ) : Price {
        private val multipliers = ConcurrentHashMap<UUID, Double>()
        private val api = UltraEconomy.getAPI()

        private val Player.account: Account?
            get() = api.accounts.uuid(this.uniqueId).orElse(null)

        /** Saved in EcoShop sell totals under the class name from before the package was renamed. */
        override fun getIdentifier(): String = "com.willfp.eco.internal.spigot.integrations.price.PriceFactoryUltraEconomy\$PriceUltraEconomy"

        override fun canAfford(player: Player, multiplier: Double): Boolean = player.account?.getBalance(currency)?.onHand ?: 0.0 >= getValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) {
            player.account?.getBalance(currency)?.removeHand(getValue(player, multiplier))
        }

        override fun giveTo(player: Player, multiplier: Double) {
            player.account?.getBalance(currency)?.addHand(getValue(player, multiplier))
        }

        override fun getValue(player: Player, multiplier: Double): Double = function(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player.uniqueId] = multiplier
        }
    }
}
