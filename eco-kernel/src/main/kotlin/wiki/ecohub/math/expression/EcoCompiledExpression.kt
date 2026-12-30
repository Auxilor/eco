package wiki.ecohub.math.expression

import wiki.ecohub.math.RandomSource
import wiki.ecohub.math.ThreadLocalRandomSource
import wiki.ecohub.math.expression.parse.Constant
import wiki.ecohub.math.expression.parse.LiteralValue
import wiki.ecohub.math.expression.parse.Value

/**
 * The eco implementation of [CompiledExpression].
 *
 * Constant expressions are folded to a single value; anything else is compiled to a
 * [BytecodeExpression] once, in the constructor.
 *
 * @param value The parsed expression tree.
 * @param variableCount The number of variables the expression expects.
 */
class EcoCompiledExpression(
    private val value: Value,
    private val variableCount: Int
) : CompiledExpression {
    private val isConstant: Boolean = value is LiteralValue || value is Constant
    private val constantValue: Double = if (isConstant) value.getValue(EMPTY_VARS) else 0.0
    private val bytecode: BytecodeExpression? = if (!isConstant) BytecodeExpression.compile(value) else null
    private val deterministic: Boolean = bytecode?.isDeterministic != false

    override fun evaluate(vararg values: Double): Double = evaluateAll(values)

    override fun evaluate(random: RandomSource, vararg values: Double): Double = evaluateAll(values, random)

    /**
     * Evaluate the expression, reading the variables straight from an array.
     *
     * @param values The variable values, in positional order.
     * @param random The random source.
     * @return The result.
     * @throws ExpressionEvaluationException If there are too few values.
     */
    fun evaluateAll(values: DoubleArray, random: RandomSource = ThreadLocalRandomSource): Double {
        if (values.size < variableCount) {
            throw ExpressionEvaluationException("Expected $variableCount variable values but got ${values.size}")
        }
        if (isConstant) return constantValue
        return checkNotNull(bytecode).evaluate(values, random)
    }

    /**
     * Evaluate an expression that takes no variables, using the thread-local random source.
     *
     * @return The result.
     * @throws ExpressionEvaluationException If the expression expects variables.
     */
    fun evaluate(): Double = evaluate(ThreadLocalRandomSource)

    /**
     * Evaluate an expression that takes no variables.
     *
     * @param random The random source.
     * @return The result.
     * @throws ExpressionEvaluationException If the expression expects variables.
     */
    fun evaluate(random: RandomSource): Double {
        if (variableCount > 0) {
            throw ExpressionEvaluationException("Expected $variableCount variable values")
        }
        if (isConstant) return constantValue
        return checkNotNull(bytecode).evaluate(EMPTY_VARS, random)
    }

    override fun getVariableCount(): Int = variableCount

    override fun isDeterministic(): Boolean = deterministic

    /**
     * Create a fresh copy over the same expression tree.
     *
     * @return The copy.
     */
    fun clone(): EcoCompiledExpression = EcoCompiledExpression(value, variableCount)

    override fun toString() = value.toString()

    /**
     * Shared constants.
     */
    companion object {
        private val EMPTY_VARS = DoubleArray(0)
    }
}
