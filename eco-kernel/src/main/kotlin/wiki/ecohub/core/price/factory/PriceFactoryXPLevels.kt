package wiki.ecohub.core.price.factory

import org.bukkit.entity.Player
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/**
 * Creates experience level prices, named `l`, `levels`, `xplevels` or `explevels`.
 */
@LookupKey("l", "levels", "xplevels", "explevels", name = "XP levels")
object PriceFactoryXPLevels : PriceFactory {
    override fun getNames() = listOf(
        "l",
        "levels",
        "xplevels",
        "explevels",
    )

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price = PriceXPLevel(baseContext) { function.get(it).roundToInt() }

    private class PriceXPLevel(
        private val baseContext: PlaceholderContext,
        private val level: (PlaceholderContext) -> Int
    ) : Price {
        private val multipliers = ConcurrentHashMap<UUID, Double>()

        override fun canAfford(player: Player, multiplier: Double) = player.level >= getValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) {
            player.level -= getValue(player, multiplier).roundToInt()
        }

        override fun giveTo(player: Player, multiplier: Double) {
            player.level += getValue(player, multiplier).roundToInt()
        }

        override fun getValue(player: Player, multiplier: Double): Double = level(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player.uniqueId] = multiplier
        }

        override fun getIdentifier(): String = "eco:xp-levels"
    }
}
