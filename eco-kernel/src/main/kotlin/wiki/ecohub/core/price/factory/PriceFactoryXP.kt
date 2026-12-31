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

private const val MID_LEVELS = 15
private const val HIGH_LEVELS = 30
private const val LOW_BASE = 7
private const val MID_BASE = 37
private const val HIGH_BASE = 112
private const val LOW_STEP = 2
private const val MID_STEP = 5
private const val HIGH_STEP = 9

// XP Formula from NMS Player
private fun getXPNeededForLevel(level: Int): Int = when {
    level >= HIGH_LEVELS -> HIGH_BASE + (level - HIGH_LEVELS) * HIGH_STEP
    level >= MID_LEVELS -> MID_BASE + (level - MID_LEVELS) * MID_STEP
    else -> LOW_BASE + level * LOW_STEP
}

/**
 * Creates experience point prices, named `xp`, `exp` or `experience`.
 */
@LookupKey("xp", "exp", "experience", name = "XP points")
object PriceFactoryXP : PriceFactory {
    override fun getNames() = listOf(
        "xp",
        "exp",
        "experience"
    )

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price = PriceXP(baseContext) { function.get(it).roundToInt() }

    private class PriceXP(
        private val baseContext: PlaceholderContext,
        private val xp: (PlaceholderContext) -> Int
    ) : Price {
        private val multipliers = ConcurrentHashMap<UUID, Double>()

        override fun canAfford(player: Player, multiplier: Double): Boolean {
            var totalExperience = 0
            for (level in 0 until player.level) {
                totalExperience += getXPNeededForLevel(level)
            }

            totalExperience += (player.exp * getXPNeededForLevel(player.level)).toInt()

            return totalExperience >= getValue(player, multiplier).roundToInt()
        }

        override fun pay(player: Player, multiplier: Double) {
            takeXP(player, getValue(player, multiplier).roundToInt())
        }

        // Implementation notes:
        // - `player.exp = 1f`: Handle recursive level down
        private fun takeXP(player: Player, amount: Int) {
            val currentLevel = player.level
            val currentExp = player.exp * getXPNeededForLevel(currentLevel)

            if (currentExp >= amount) {
                player.exp = (currentExp - amount) / getXPNeededForLevel(currentLevel)
            } else {
                player.exp = 1f
                player.level = (currentLevel - 1).coerceAtLeast(0)
                takeXP(player, (amount - currentExp).toInt())
            }
        }

        override fun giveTo(player: Player, multiplier: Double) {
            player.giveExp(getValue(player, multiplier).roundToInt())
        }

        override fun getValue(player: Player, multiplier: Double): Double = xp(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player.uniqueId] = multiplier
        }

        override fun getIdentifier(): String = "eco:xp"
    }
}
