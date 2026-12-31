package wiki.ecohub.core.price

import org.bukkit.Material
import org.bukkit.entity.Player
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.item.HashedItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.math.MathContext
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Function

/**
 * Item-based price.
 *
 * @param baseContext The base PlaceholderContext.
 * @param function    The function to get the amount of items to remove.
 * @property item        The item.
 */
@LookupKey(
    "<item>",
    name = "[Items](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system)",
    description = "Any item lookup, such as `diamond` or `ecoitems:<id>`."
)
class PriceItem(
    /**
     * The base PlaceholderContext.
     */
    private val baseContext: PlaceholderContext,

    /**
     * The amount of items.
     */
    private val function: PlaceholderContextSupplier<Double>,

    /**
     * The item.
     */
    val item: TestableItem
) : Price {
    /**
     * The multipliers.
     */
    private val multipliers = ConcurrentHashMap<UUID, Double>()

    /**
     * Create a new item-based price.
     *
     * @param amount The amount.
     * @param item   The item.
     */
    constructor(
        amount: Int,
        item: TestableItem
    ) : this(PlaceholderContext.EMPTY, PlaceholderContextSupplier { amount.toDouble() }, item)

    /**
     * Create a new item-based price.
     *
     * @param baseContext The base MathContext.
     * @param function    The function to get the amount of items to remove.
     * @param item        The item.
     */
    @Deprecated("Use PriceItem(PlaceholderContext, PlaceholderContextSupplier, TestableItem) instead.")
    @Suppress("DEPRECATION")
    constructor(
        baseContext: MathContext,
        function: Function<MathContext, Double>,
        item: TestableItem
    ) : this(baseContext.toPlaceholderContext(), PlaceholderContextSupplier { context ->
        function.apply(context.toMathContext())
    }, item)

    override fun canAfford(
        player: Player,
        multiplier: Double
    ): Boolean {
        val toRemove = getValue(player, multiplier).toInt()
        if (toRemove <= 0) {
            return true
        }

        var count = 0

        for (itemStack in player.inventory.contents) {
            if (item.matches(itemStack)) {
                count += checkNotNull(itemStack).amount
            }
        }

        return count >= toRemove
    }

    @Suppress("DEPRECATION")
    override fun pay(
        player: Player,
        multiplier: Double
    ) {
        val toRemove = getValue(player, multiplier).toInt()
        var count = 0

        for (itemStack in player.inventory.contents) {
            if (count >= toRemove) {
                break
            }

            if (item.matches(itemStack)) {
                val itemAmount = checkNotNull(itemStack).amount
                val remaining = toRemove - count

                if (itemAmount > remaining) {
                    itemStack.amount = itemAmount - remaining
                } else {
                    itemStack.amount = 0
                    itemStack.type = Material.AIR
                }

                count += itemAmount
            }
        }
    }

    override fun giveTo(
        player: Player,
        multiplier: Double
    ) {
        val itemStack = item.getItem().clone()
        itemStack.amount = getValue(player, multiplier).toInt()

        DropQueue(player)
            .addItem(itemStack)
            .forceTelekinesis()
            .push()
    }

    override fun getValue(
        player: Player,
        multiplier: Double
    ): Double {
        return Math.toIntExact(
            Math.round(
                this.function.get(baseContext.copyWithPlayer(player))
                        * getMultiplier(player) * multiplier
            )
        ).toDouble()
    }

    override fun getMultiplier(player: Player): Double = this.multipliers.getOrDefault(player.uniqueId, 1.0)

    override fun setMultiplier(
        player: Player,
        multiplier: Double
    ) {
        this.multipliers[player.uniqueId] = multiplier
    }

    override fun getIdentifier(): String = "eco:item-" + HashedItem.from(this.item.getItem()).hash
}
