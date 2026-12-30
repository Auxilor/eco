@file:JvmName("NumberUtilsExtensions")

package wiki.ecohub.math

import org.bukkit.entity.Player
import wiki.ecohub.core.Eco
import wiki.ecohub.math.NumberUtils.bias
import wiki.ecohub.ui.placeholder.AdditionalPlayer
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderInjectable
import java.text.DecimalFormat
import java.util.concurrent.ConcurrentSkipListMap
import java.util.concurrent.ThreadLocalRandom
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

private const val RADIANS_TO_INDEX = 10_430.378f
private const val QUARTER_TURN = 16_384.0f
private const val INDEX_MASK = 0xffff
private const val MAX_NUMERAL = 4096

/**
 * Utilities / API methods for numbers.
 */
object NumberUtils {
    /**
     * Sin lookup table, holding one full period of sine sampled at 65536 points.
     */
    private val SIN_LOOKUP = DoubleArray(65_536) { sin(it.toDouble() * 3.141592653589793 * 2.0 / 65_536.0) }

    /**
     * Set of roman numerals to look up, mapping value to numeral.
     */
    private val NUMERALS = ConcurrentSkipListMap<Int, String>().apply {
        put(1000, "M")
        put(900, "CM")
        put(500, "D")
        put(400, "CD")
        put(100, "C")
        put(90, "XC")
        put(50, "L")
        put(40, "XL")
        put(10, "X")
        put(9, "IX")
        put(5, "V")
        put(4, "IV")
        put(1, "I")
    }

    /**
     * Epsilon, the tolerance used when comparing doubles for equality.
     */
    private const val EPSILON = 1e-6

    /**
     * Get the sine of an angle.
     *
     * This is an approximation read from a lookup table rather than an exact calculation, so it is
     * faster but less precise than [Math.sin].
     *
     * @param a The angle, in radians.
     * @return The approximate sine, between -1 and 1.
     */
    @JvmStatic
    fun fastSin(a: Double): Double = SIN_LOOKUP[(a.toFloat() * RADIANS_TO_INDEX).toInt() and INDEX_MASK]

    /**
     * Get the cosine of an angle.
     *
     * This is an approximation read from a lookup table rather than an exact calculation, so it is
     * faster but less precise than [Math.cos].
     *
     * @param a The angle, in radians.
     * @return The approximate cosine, between -1 and 1.
     */
    @JvmStatic
    fun fastCos(a: Double): Double = SIN_LOOKUP[(a.toFloat() * RADIANS_TO_INDEX + QUARTER_TURN).toInt() and INDEX_MASK]

    /**
     * Bias the input value according to a curve.
     *
     * @param input The input value.
     * @param bias  The bias between -1 and 1, where higher values bias input values to lower output values.
     * @return The biased output.
     */
    @JvmStatic
    fun bias(
        input: Double,
        bias: Double
    ): Double {
        val k = (1 - bias).pow(3)

        return input * k / (input * k - input + 1)
    }

    /**
     * Get Roman Numeral from number.
     *
     * Only numbers from 1 to 4096 inclusive are converted; anything outside that range is returned
     * as its plain decimal string.
     *
     * @param number The number to convert.
     * @return The number, converted to a roman numeral, or its decimal string if out of range.
     */
    @JvmStatic
    fun toNumeral(number: Int): String {
        if (number !in 1..MAX_NUMERAL) {
            return number.toString()
        }

        val floor = NUMERALS.floorKey(number)
        if (number == floor) {
            return NUMERALS.getValue(number)
        }

        return NUMERALS.getValue(floor) + toNumeral(number - floor)
    }

    /**
     * Get number from roman numeral.
     *
     * @param numeral The numeral to convert.
     * @return The number, converted from a roman numeral, or zero if the string is empty or does
     *         not start with a recognised numeral.
     */
    @JvmStatic
    fun fromNumeral(numeral: String): Int {
        if (numeral.isEmpty()) {
            return 0
        }

        for ((value, symbol) in NUMERALS.descendingMap()) {
            if (numeral.startsWith(symbol)) {
                return value + fromNumeral(numeral.substring(symbol.length))
            }
        }

        return 0
    }

    /**
     * Generate random integer in range, where both bounds are inclusive.
     *
     * @param min Minimum, inclusive.
     * @param max Maximum, inclusive.
     * @return Random integer, or min if min and max are equal.
     */
    @JvmStatic
    fun randInt(
        min: Int,
        max: Int
    ): Int {
        if (min == max) {
            return min
        }

        return ThreadLocalRandom.current().nextInt(min, max + 1)
    }

    /**
     * Generate random double in range, where the minimum is inclusive and the maximum exclusive.
     *
     * The bounds are ordered internally, so passing them the wrong way round is safe.
     *
     * @param min Minimum, inclusive.
     * @param max Maximum, exclusive.
     * @return Random double, or min if the two bounds differ by less than 1e-6.
     */
    @JvmStatic
    fun randFloat(
        min: Double,
        max: Double
    ): Double {
        if (abs(min - max) < EPSILON) {
            return min
        }

        return ThreadLocalRandom.current().nextDouble(minOf(a = min, b = max), maxOf(a = min, b = max))
    }

    /**
     * Generate random double with a triangular distribution.
     *
     * @param minimum Minimum, inclusive.
     * @param maximum Maximum, inclusive.
     * @param peak    The most likely value, which should lie between the minimum and the maximum.
     * @return Random double between the minimum and the maximum.
     */
    @JvmStatic
    fun triangularDistribution(
        minimum: Double,
        maximum: Double,
        peak: Double
    ): Double {
        val fraction = (peak - minimum) / (maximum - minimum)
        val random = Math.random()

        return if (random < fraction) {
            minimum + sqrt(random * (maximum - minimum) * (peak - minimum))
        } else {
            maximum - sqrt((1 - random) * (maximum - minimum) * (maximum - peak))
        }
    }

    /**
     * Get Log base 2 of a number, truncated to an integer.
     *
     * @param a The number.
     * @return The result, rounded towards zero.
     */
    @JvmStatic
    fun log2(a: Int): Int = logBase(a = a.toDouble(), base = 2.0).toInt()

    /**
     * Log with a base.
     *
     * @param a    The number.
     * @param base The base.
     * @return The logarithm.
     */
    @JvmStatic
    fun logBase(
        a: Double,
        base: Double
    ): Double = ln(a) / ln(base)

    /**
     * Format double to string.
     *
     * The number is rounded to two decimal places, and whole numbers are rendered without any
     * decimal part, so `12.345` becomes `12.35` and `12.0` becomes `12`.
     *
     * @param toFormat The number to format.
     * @return Formatted.
     */
    @JvmStatic
    fun format(toFormat: Double): String {
        val formatted = DecimalFormat("0.00").format(toFormat)

        return if (formatted.endsWith("00")) toFormat.roundToLong().toString() else formatted
    }

    /**
     * Format double to string with comma thousands separators.
     *
     * The number is rounded to two decimal places and a trailing `.00` is stripped, so
     * `1234.5` becomes `1,234.50` and `1234.0` becomes `1,234`.
     *
     * @param toFormat The number to format.
     * @return Formatted.
     */
    @JvmStatic
    fun formatWithCommas(toFormat: Double): String {
        val formatted = DecimalFormat("#,##0.00").format(toFormat)

        return if (formatted.endsWith(".00")) formatted.substring(startIndex = 0, endIndex = formatted.length - 3) else formatted
    }

    /**
     * Evaluate an expression.
     *
     * @param expression The expression.
     * @return The value of the expression, or zero if invalid.
     */
    @JvmStatic
    fun evaluateExpression(expression: String): Double = evaluateExpression(expression, PlaceholderContext.EMPTY)

    /**
     * Evaluate an expression with respect to a player (for placeholders).
     *
     * @param expression The expression.
     * @param player     The player, or null to evaluate without a player.
     * @return The value of the expression, or zero if invalid.
     */
    @JvmStatic
    fun evaluateExpression(
        expression: String,
        player: Player?
    ): Double = evaluateExpression(expression, player, null)

    /**
     * Evaluate an expression with respect to a player (for placeholders).
     *
     * @param expression The expression.
     * @param player     The player, or null to evaluate without a player.
     * @param context    The injectable context to resolve placeholders against, or null for none.
     * @return The value of the expression, or zero if invalid.
     */
    @JvmStatic
    fun evaluateExpression(
        expression: String,
        player: Player?,
        context: PlaceholderInjectable?
    ): Double = evaluateExpression(expression, player, context, ArrayList())

    /**
     * Evaluate an expression with respect to a player (for placeholders).
     *
     * @param expression        The expression.
     * @param player            The player, or null to evaluate without a player.
     * @param context           The injectable context to resolve placeholders against, or null for none.
     * @param additionalPlayers Additional players to parse placeholders for.
     * @return The value of the expression, or zero if invalid.
     */
    @JvmStatic
    fun evaluateExpression(
        expression: String,
        player: Player?,
        context: PlaceholderInjectable?,
        additionalPlayers: Collection<AdditionalPlayer>
    ): Double {
        return evaluateExpression(
            expression,
            PlaceholderContext(
                player,
                itemStack = null,
                injectableContext = context,
                additionalPlayers
            )
        )
    }

    /**
     * Evaluate an expression in a context.
     *
     * @param expression The expression.
     * @param context    The context.
     * @return The value of the expression, or zero if invalid.
     */
    @JvmStatic
    @Deprecated(
        "Use evaluateExpression(String, PlaceholderContext) instead.",
        ReplaceWith("NumberUtils.evaluateExpression(expression, context.toPlaceholderContext())")
    )
    @Suppress("DEPRECATION", "REMOVAL")
    fun evaluateExpression(
        expression: String,
        context: MathContext
    ): Double = evaluateExpression(expression, context.toPlaceholderContext())

    /**
     * Evaluate an expression in a context.
     *
     * @param expression The expression.
     * @param context    The context.
     * @return The value of the expression, or zero if invalid.
     */
    @JvmStatic
    fun evaluateExpression(
        expression: String,
        context: PlaceholderContext
    ): Double = evaluateExpressionOrNull(expression, context) ?: 0.0

    /**
     * Evaluate an expression in a context.
     *
     * @param expression The expression.
     * @param context    The context.
     * @return The value of the expression, or null if invalid.
     */
    @JvmStatic
    fun evaluateExpressionOrNull(
        expression: String,
        context: PlaceholderContext
    ): Double? = Eco.get().evaluate(expression, context)
}

/**
 * Generate a random integer in a range, where both bounds are inclusive.
 *
 * @param min The minimum value, inclusive.
 * @param max The maximum value, inclusive.
 * @return The random integer, or min if min and max are equal.
 * @see NumberUtils.randInt
 */
fun randInt(min: Int, max: Int) =
    NumberUtils.randInt(min, max)

/**
 * Generate a random double in a range, where the minimum is inclusive and the maximum exclusive.
 *
 * The bounds are ordered internally, so passing them the wrong way round is safe. If they differ
 * by less than 1e-6 then min is returned.
 *
 * @param min The minimum value, inclusive.
 * @param max The maximum value, exclusive.
 * @return The random double.
 * @see NumberUtils.randFloat
 */
fun randDouble(min: Double, max: Double) =
    NumberUtils.randFloat(min, max)

/**
 * Generate a random float in a range, where the minimum is inclusive and the maximum exclusive.
 *
 * The value is generated as a double and narrowed to a float. The bounds are ordered internally,
 * so passing them the wrong way round is safe. If they differ by less than 1e-6 then min is returned.
 *
 * @param min The minimum value, inclusive.
 * @param max The maximum value, exclusive.
 * @return The random float.
 * @see NumberUtils.randFloat
 */
fun randFloat(min: Float, max: Float) =
    NumberUtils.randFloat(min = min.toDouble(), max = max.toDouble()).toFloat()

/**
 * Evaluate a mathematical expression with no placeholder context.
 *
 * @param expression The expression.
 * @return The value of the expression, or zero if it is invalid.
 * @see NumberUtils.evaluateExpression
 */
fun evaluateExpression(expression: String) =
    NumberUtils.evaluateExpression(expression)

/**
 * Evaluate a mathematical expression, translating placeholders against a context first.
 *
 * @param expression The expression.
 * @param context    The context to translate placeholders with respect to.
 * @return The value of the expression, or zero if it is invalid.
 * @see NumberUtils.evaluateExpression
 */
fun evaluateExpression(expression: String, context: PlaceholderContext) =
    NumberUtils.evaluateExpression(expression, context)

/**
 * Evaluate a mathematical expression, translating placeholders against a context first,
 * distinguishing an invalid expression from one that evaluates to zero.
 *
 * @param expression The expression.
 * @param context    The context to translate placeholders with respect to.
 * @return The value of the expression, or null if it is invalid.
 * @see NumberUtils.evaluateExpressionOrNull
 */
fun evaluateExpressionOrNull(expression: String, context: PlaceholderContext) =
    NumberUtils.evaluateExpressionOrNull(expression, context)
