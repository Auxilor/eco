package wiki.ecohub.core.price

import wiki.ecohub.core.price.Prices.create
import wiki.ecohub.core.price.Prices.registerPriceFactory
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.math.MathContext
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger

/**
 * Class to manage prices.
 */
object Prices {
    /**
     * All factories.
     */
    private val FACTORIES: MutableMap<String, PriceFactory> = ConcurrentHashMap()

    /**
     * The names currently held by built-in (default) factories.
     *
     * These can be taken over by a factory registered later, as a currency provided
     * by another plugin should win over an eco default with the same name.
     */
    private val DEFAULT_NAMES: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /**
     * The logger used to report factories taking over a default name.
     */
    private val LOGGER: Logger = Logger.getLogger("eco")

    /**
     * Get an immutable snapshot of all loaded price factory names.
     *
     * Names are lowercased, as that is how they are keyed on registration.
     *
     * @return An immutable set containing all loaded factory names.
     */
    @JvmStatic
    fun allLoadedFactories(): Set<String> = FACTORIES.keys.toSet()

    /**
     * Register a new price factory under each of its names.
     *
     * Implementation notes:
     * - `if (!DEFAULT_NAMES.contains(key))`: Defaults are placeholders for names nobody else has claimed yet.
     *
     * @param factory The factory.
     * @throws IllegalStateException If a different factory is already registered under one of the names.
     */
    @JvmStatic
    fun registerPriceFactory(factory: PriceFactory) {
        for (name in factory.getNames()) {
            val key = name.lowercase()
            val existing = FACTORIES[key]

            if (existing != null && existing !== factory) {
                check(DEFAULT_NAMES.contains(key)) {
                    "A price factory is already registered under the name '$key' (${existing.javaClass.name}). " +
                        "Cannot register ${factory.javaClass.name}."
                }

                LOGGER.warning(
                    "Price factory ${factory.javaClass.name} has taken over the name '$key' " +
                        "from the eco default (${existing.javaClass.name})."
                )
            }

            DEFAULT_NAMES.remove(key)
            FACTORIES[key] = factory
        }
    }

    /**
     * Register a built-in price factory under each of its names.
     *
     * Unlike [registerPriceFactory], the names registered here can later be
     * taken over by another factory without throwing, and a name already held by a non-default
     * factory is left alone.
     *
     * @param factory The factory.
     */
    @JvmStatic
    fun registerDefaultPriceFactory(factory: PriceFactory) {
        for (name in factory.getNames()) {
            val key = name.lowercase()

            if (FACTORIES.containsKey(key) && !DEFAULT_NAMES.contains(key)) {
                continue
            }

            FACTORIES[key] = factory
            DEFAULT_NAMES.add(key)
        }
    }

    /**
     * Unregister a price factory by exact instance.
     *
     * Only removes a name mapping if it currently points to this exact factory,
     * so it cannot evict a different factory that owns the same name.
     *
     * @param factory The factory to unregister.
     */
    @JvmStatic
    fun unregisterPriceFactory(factory: PriceFactory) {
        for (name in factory.getNames()) {
            val key = name.lowercase()

            if (FACTORIES.remove(key, factory)) {
                DEFAULT_NAMES.remove(key)
            }
        }
    }

    /**
     * Unregister whatever price factory is registered under a name.
     *
     * @param name The name to unregister.
     */
    @JvmStatic
    fun unregisterPriceFactory(name: String) {
        val key = name.lowercase()

        FACTORIES.remove(key)
        DEFAULT_NAMES.remove(key)
    }

    /**
     * Create price from an expression (representing the value),
     * and a price name.
     *
     * Supports items as price names.
     *
     * @param expression The expression for the value.
     * @param priceName  The price name, or null to use the economy price.
     * @return The price, or free if invalid.
     */
    @JvmStatic
    fun create(
        expression: String,
        priceName: String?
    ): Price = create(expression, priceName, PlaceholderContext.EMPTY)

    /**
     * Create price from an expression (representing the value),
     * and a price name. Uses a context to parse the expression.
     *
     * Supports items as price names.
     *
     * @param expression The expression for the value.
     * @param priceName  The price name, or null to use the economy price.
     * @param context    The math context to parse the expression.
     * @return The price, or free if invalid.
     */
    @JvmStatic
    @Deprecated("Use create(String, String, PlaceholderContext) instead.")
    @Suppress("DEPRECATION")
    fun create(
        expression: String,
        priceName: String?,
        context: MathContext
    ): Price = create(expression, priceName, context.toPlaceholderContext())

    /**
     * Create price from an expression (representing the value),
     * and a price name. Uses a context to parse the expression.
     *
     * Supports items as price names.
     *
     * Implementation notes:
     * - `if (priceName == null)`: Default to economy
     * - `if (factory == null)`: If no price factory, default to item price
     *
     * @param expression The expression for the value.
     * @param priceName  The price name, or null to use the economy price.
     * @param context    The placeholder context used to parse the expression.
     * @return The price, or free if invalid.
     */
    @JvmStatic
    fun create(
        expression: String,
        priceName: String?,
        context: PlaceholderContext
    ): Price {
        val function = PlaceholderContextSupplier { placeholderContext ->
            NumberUtils.evaluateExpression(
                expression,
                placeholderContext
            )
        }

        if (priceName == null) {
            return PriceEconomy(context, function)
        }

        val factory = FACTORIES[priceName]

        if (factory == null) {
            val item = Items.lookup(priceName)

            if (item is EmptyTestableItem) {
                return PriceFree()
            }

            return PriceItem(context, function, item)
        } else {
            return factory.create(context, function)
        }
    }
}
