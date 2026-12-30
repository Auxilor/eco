package wiki.ecohub.core.price

import wiki.ecohub.math.MathContext
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.function.Function

/**
 * Create prices.
 *
 * Override create(PlaceholderContext, PlaceholderContextSupplier), other methods
 * are for backwards compatibility.
 */
interface PriceFactory {
    /**
     * Get the names (how the price looks in lookup strings).
     *
     * For example, for XP Levels this would be 'l', 'xpl', 'levels', etc.
     *
     * @return The allowed names.
     */
    fun getNames(): List<String>

    /**
     * Create the price.
     *
     * @param value The value.
     * @return The price.
     */
    @Deprecated("Use create(PlaceholderContext, PlaceholderContextSupplier) instead.")
    fun create(value: Double): Price = create(PlaceholderContext.EMPTY) { value }

    /**
     * Create the price.
     *
     * @param baseContext The base MathContext.
     * @param function    The function to use. Should use [MathContext.copyWithPlayer] on calls.
     * @return The price.
     */
    @Deprecated("Use create(PlaceholderContext, PlaceholderContextSupplier) instead.")
    @Suppress("DEPRECATION")
    fun create(
        baseContext: MathContext,
        function: Function<MathContext, Double>
    ): Price {
        return create(baseContext.toPlaceholderContext()) { context: PlaceholderContext ->
            function.apply(context.toMathContext())
        }
    }

    /**
     * Create the price.
     *
     * @param baseContext The base PlaceholderContext.
     * @param function    The function to use. Should use [PlaceholderContext.copyWithPlayer] on calls.
     * @return The price.
     */
    @Suppress("DEPRECATION")
    fun create(
        baseContext: PlaceholderContext,
        function: PlaceholderContextSupplier<Double>
    ): Price {
        return create(baseContext.toMathContext(), Function { context: MathContext ->
            function.get(context.toPlaceholderContext())
        })
    }
}
