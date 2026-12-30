package wiki.ecohub.math

import dev.romainguy.kotlin.math.Float2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Get the cosine and sine of this angle.
 *
 * @return A vector of the cosine as x and the sine as y.
 */
fun Float.cosSin(): Float2 =
    Float2(x = cos(this), y = sin(this))

/**
 * Convert this number to a Roman numeral.
 *
 * The receiver is first truncated to an `Int`. Values from 1 to 4096 inclusive are converted
 * to a Roman numeral; anything outside that range is returned as its plain decimal string.
 *
 * @return The Roman numeral, or the plain decimal string if out of range.
 * @see NumberUtils.toNumeral
 */
fun Number.toNumeral(): String =
    NumberUtils.toNumeral(this.toInt())

/**
 * Format this number as a string with comma thousands separators.
 *
 * The receiver is first widened to a `Double`. The value is rounded to two decimal places,
 * and a trailing `.00` is stripped, so `1234.5` becomes `1,234.50` and `1234.0` becomes `1,234`.
 *
 * @return The formatted number.
 * @see NumberUtils.formatWithCommas
 */
fun Number.formatWithCommas(): String =
    NumberUtils.formatWithCommas(this.toDouble())

/** Treat any value below 1 as effectively unlimited. */
fun Int.infiniteIfNegative() = if (this < 1) Int.MAX_VALUE else this
