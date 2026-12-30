package wiki.ecohub.core.price

import org.bukkit.entity.Player
import wiki.ecohub.math.MathContext
import wiki.ecohub.provider.economy.ExternalEconomyService
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.math.BigDecimal
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Function

/**
 * Economy-based price (for Vault, Treasury, etc.)
 *
 * @param baseContext The base context.
 * @param function    The function.
 */
class PriceEconomy(
    /**
     * The base placeholder context.
     */
    private val baseContext: PlaceholderContext,

    /**
     * The value of the price.
     */
    private val function: PlaceholderContextSupplier<Double>
) : Price {
    /**
     * The multipliers.
     */
    private val multipliers = ConcurrentHashMap<UUID, Double>()

    /**
     * Create a new economy-based price.
     *
     * @param value The value.
     */
    constructor(value: Double) : this(PlaceholderContext.EMPTY, PlaceholderContextSupplier { value })

    /**
     * Create a new economy-based price.
     *
     * @param baseContext The base context.
     * @param function    The function.
     */
    @Deprecated("Use PriceEconomy(PlaceholderContext, PlaceholderContextSupplier) instead.")
    @Suppress("DEPRECATION")
    constructor(
        baseContext: MathContext,
        function: Function<MathContext, Double>
    ) : this(baseContext.toPlaceholderContext(), PlaceholderContextSupplier { context ->
        function.apply(context.toMathContext())
    })

    override fun canAfford(
        player: Player,
        multiplier: Double
    ): Boolean = ExternalEconomyService.getBalance(player).toDouble() >= getValue(player, multiplier)

    override fun pay(
        player: Player,
        multiplier: Double
    ) {
        ExternalEconomyService.removeMoney(player, BigDecimal.valueOf(getValue(player, multiplier)))
    }

    override fun giveTo(
        player: Player,
        multiplier: Double
    ) {
        ExternalEconomyService.giveMoney(player, BigDecimal.valueOf(getValue(player, multiplier)))
    }

    override fun getValue(
        player: Player,
        multiplier: Double
    ): Double = this.function.get(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

    override fun getMultiplier(player: Player): Double = this.multipliers.getOrDefault(player.uniqueId, 1.0)

    override fun setMultiplier(
        player: Player,
        multiplier: Double
    ) {
        this.multipliers[player.uniqueId] = multiplier
    }

    override fun getIdentifier(): String = "eco:economy"
}
