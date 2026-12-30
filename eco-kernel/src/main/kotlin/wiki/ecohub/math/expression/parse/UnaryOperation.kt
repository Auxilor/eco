package wiki.ecohub.math.expression.parse

/**
 * A unary operator applied to a value.
 *
 * @property operator The operator.
 * @property first The operand.
 */
data class UnaryOperation(
    val operator: UnaryOperator,
    val first: Value
) : Value {
    override fun getType() = TokenType.UNARY_OPERATION

    override fun getValue(variableValues: DoubleArray) =
        operator.getOperation().applyAsDouble(first.getValue(variableValues))

    override fun getClone() = UnaryOperation(operator, first.getClone())

    override fun toString() = "(${operator.getSymbol()}${first})"
}
