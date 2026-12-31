package wiki.ecohub.modules.economy.price

import org.black_ixx.playerpoints.PlayerPoints
import org.bukkit.entity.Player
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/**
 * Price factory for PlayerPoints, named `player_points` or `p_points`.
 *
 * Values are rounded to whole points when paid or given.
 */
class PriceFactoryPlayerPoints : PriceFactory {
    override fun getNames() = listOf(
        "player_points",
        "p_points"
    )

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price = PricePlayerPoints(baseContext) { function.get(it).roundToInt() }

    private class PricePlayerPoints(
        private val baseContext: PlaceholderContext,
        private val function: (PlaceholderContext) -> Int
    ) : Price {
        private val api = PlayerPoints.getInstance().api
        private val multipliers = ConcurrentHashMap<UUID, Double>()

        /** Saved in EcoShop sell totals under the class name from before the package was renamed. */
        override fun getIdentifier(): String = "com.willfp.eco.internal.spigot.integrations.price.PriceFactoryPlayerPoints\$PricePlayerPoints"

        override fun canAfford(player: Player, multiplier: Double): Boolean = api.look(player.uniqueId) >= getValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) {
            api.take(player.uniqueId, getValue(player, multiplier).roundToInt())
        }

        override fun giveTo(player: Player, multiplier: Double) {
            api.give(player.uniqueId, getValue(player, multiplier).roundToInt())
        }

        override fun getValue(player: Player, multiplier: Double): Double = function(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player.uniqueId] = multiplier
        }
    }
}
