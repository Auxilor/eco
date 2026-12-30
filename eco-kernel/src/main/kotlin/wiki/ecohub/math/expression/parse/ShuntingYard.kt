package wiki.ecohub.math.expression.parse


/**
 * Builds an expression tree from infix values and binary operators, respecting priority and associativity.
 *
 * Operations on two constants are folded to a literal as they are built.
 */
class ShuntingYard {
    private val operators = ArrayDeque<BinaryOperator>()
    private val stack = ArrayDeque<Value>()

    /**
     * Push a binary operator, first reducing any stacked operators that bind at least as tightly.
     *
     * @param operator The operator.
     */
    fun addOperator(operator: BinaryOperator) {
        while (operators.isNotEmpty() && shouldPopOperator(incoming = operator, top = operators.last())) {
            createOperation()
        }
        operators.addLast(operator)
    }

    private fun shouldPopOperator(incoming: BinaryOperator, top: BinaryOperator): Boolean =
        if (incoming.isRightAssociative()) {
            incoming.getPriority() < top.getPriority()
        } else {
            incoming.getPriority() <= top.getPriority()
        }

    /**
     * Push a value.
     *
     * @param value The value.
     */
    fun addValue(value: Value) {
        stack.addLast(value)
    }

    private fun createOperation() {
        val op = operators.removeLast()
        val right = stack.removeLast()
        val left = stack.removeLast()
        if (isCompileTimeConstant(right) && isCompileTimeConstant(left)) {
            stack.addLast(LiteralValue(op.getOperation().applyAsDouble(left.getValue(EMPTY_VARS), right.getValue(EMPTY_VARS))))
        } else {
            stack.addLast(BinaryOperation(operator = op, first = left, second = right))
        }
    }

    /**
     * Reduce everything left and return the root of the tree.
     *
     * @return The expression tree.
     */
    fun finish(): Value {
        while (stack.size > 1) createOperation()
        return stack.removeLast()
    }

    /**
     * Constant folding helpers.
     */
    companion object {
        private val EMPTY_VARS = DoubleArray(0)

        private fun isCompileTimeConstant(value: Value): Boolean =
            value is LiteralValue || value is Constant
    }
}
