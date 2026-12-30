package wiki.ecohub.math.expression.parse

/**
 * A binary operator applied to two values.
 *
 * @property operator The operator.
 * @property first The left operand.
 * @property second The right operand.
 */
data class BinaryOperation(
    val operator: BinaryOperator,
    val first: Value,
    val second: Value
) : Value {
    override fun getType() = TokenType.BINARY_OPERATION

    override fun getValue(variableValues: DoubleArray) =
        operator.getOperation().applyAsDouble(first.getValue(variableValues), second.getValue(variableValues))

    override fun getClone() = BinaryOperation(operator, first = first.getClone(), second = second.getClone())

    override fun toString() = "(${first}${operator.getSymbol()}${second})"
}
