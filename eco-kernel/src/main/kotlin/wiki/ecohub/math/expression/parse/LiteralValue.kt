package wiki.ecohub.math.expression.parse

/**
 * A literal number.
 *
 * @property value The number.
 */
data class LiteralValue(val value: Double) : Value {
    override fun getType() = TokenType.LITERAL_VALUE
    override fun getValue(variableValues: DoubleArray) = value
    override fun getClone() = copy()
    override fun toString() = value.toString()
}
