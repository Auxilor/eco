package wiki.ecohub.math

private const val DECIMAL_BASE = 10
private const val DECIMAL_BASE_DOUBLE = 10.0

/**
 * Allocation-free parsing of numbers from a substring.
 */
object FastNumberParsing {

    /**
     * Parse a decimal integer from part of a string, with an optional leading minus sign.
     *
     * @param input The string.
     * @param start The start index, inclusive.
     * @param end The end index, exclusive.
     * @return The parsed integer.
     * @throws NumberFormatException If the range is empty or holds a non-digit.
     */
    @JvmStatic
    fun parseInt(input: String, start: Int, end: Int): Int {
        if (start == end) throw NumberFormatException("Zero-length input")
        var i = start
        var negative = false
        if (input[i] == '-') {
            negative = true
            i++
        }
        var output = 0
        while (i < end) {
            val c = input[i]
            if (c !in '0'..'9') throw NumberFormatException("Non-numeric character in input '${input.substring(startIndex = start, endIndex = end)}'")
            output *= DECIMAL_BASE
            output += c - '0'
            i++
        }
        return if (negative) -output else output
    }

    /**
     * Parse a plain decimal number from part of a string, with an optional leading minus sign.
     *
     * Exponents are not supported.
     *
     * @param input The string.
     * @param start The start index, inclusive.
     * @param end The end index, exclusive.
     * @return The parsed number.
     * @throws NumberFormatException If the range is empty, holds a non-digit, or has a second period.
     */
    @JvmStatic
    fun parseDouble(input: String, start: Int, end: Int): Double {
        if (start == end) throw NumberFormatException("Zero-length input")
        var i = start
        var negative = false
        if (input[start] == '-') {
            negative = true
            i++
        }
        var output = 0.0
        while (i < end) {
            val c = input[i]
            if (c == '.') {
                i++
                break
            }
            output = output * DECIMAL_BASE_DOUBLE + digitOf(c, input)
            i++
        }
        var divisor = 1.0
        while (i < end) {
            val c = input[i]
            if (c == '.') throw NumberFormatException("Second period in double for input '$input'")
            output = output * DECIMAL_BASE_DOUBLE + digitOf(c, input)
            divisor *= DECIMAL_BASE_DOUBLE
            i++
        }
        if (divisor > 1.0) output /= divisor
        return if (negative) -output else output
    }

    private fun digitOf(character: Char, input: String): Int {
        if (character !in '0'..'9') throw NumberFormatException("Non-numeric character in input '$input'")

        return character - '0'
    }
}
