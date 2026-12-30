package wiki.ecohub.math.expression.function

import wiki.ecohub.math.expression.parse.TokenType
import wiki.ecohub.math.expression.parse.Value

/**
 * A call to a function with argument values.
 *
 * @param function The function.
 * @param values The arguments.
 */
class FunctionCall(
    private val function: Function,
    private val values: Array<Value>
) : Value {
    /**
     * Get the called function.
     *
     * @return The function.
     */
    fun getFunction(): Function = function
    /**
     * Get the argument values.
     *
     * @return The arguments.
     */
    fun getValues(): Array<Value> = values

    override fun getType() = TokenType.FUNCTION_CALL

    override fun getValue(variableValues: DoubleArray): Double {
        val args = DoubleArray(values.size) { values[it].getValue(variableValues) }
        return function.call(args)
    }

    override fun getClone(): Value = FunctionCall(function, values)

    override fun toString(): String {
        val sb = StringBuilder(function.getName()).append('(')
        for (i in values.indices) {
            sb.append(values[i])
            if (i != values.size - 1) sb.append(", ")
        }
        return sb.append(')').toString()
    }
}
