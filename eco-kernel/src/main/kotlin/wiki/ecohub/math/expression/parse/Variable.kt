package wiki.ecohub.math.expression.parse


/**
 * A reference to a positional variable.
 *
 * @property index The zero-based variable index.
 */
data class Variable(val index: Int) : Value {
    override fun getType() = TokenType.VARIABLE
    override fun getValue(variableValues: DoubleArray) = variableValues[index]
    override fun getClone() = Variable(index)
    override fun toString() = $$"$$${index + 1}"
}
