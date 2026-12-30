package wiki.ecohub.math.expression.parse

/**
 * A token that evaluates to a number.
 */
interface Value : Token {
    /**
     * Evaluate this value.
     *
     * @param variableValues The variable values.
     * @return The result.
     */
    fun getValue(variableValues: DoubleArray): Double
    /**
     * Get a copy of this value.
     *
     * @return The copy.
     */
    fun getClone(): Value
}
