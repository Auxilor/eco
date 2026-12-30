package wiki.ecohub.math.expression.function

import wiki.ecohub.math.expression.parse.Token
import wiki.ecohub.math.expression.parse.TokenType
import java.util.OptionalInt
import java.util.function.ToDoubleFunction

/**
 * A function that can be called from an expression.
 *
 * @param name The function name.
 * @param argCount The fixed argument count, or empty for any count.
 * @param deterministic Whether the function always gives the same result for the same arguments.
 * @param minArgCount The minimum argument count.
 * @param opcode The dedicated opcode, or null to call [function].
 * @param function The function body.
 */
class Function(
    private val name: String,
    private val argCount: OptionalInt,
    private val deterministic: Boolean = true,
    private val minArgCount: Int = 0,
    private val opcode: BuiltinOpcode? = null,
    private val function: ToDoubleFunction<DoubleArray>
) : Token {
    override fun getType() = TokenType.FUNCTION
    /**
     * Get the function name.
     *
     * @return The name.
     */
    fun getName() = name
    /**
     * Get the fixed argument count.
     *
     * @return The argument count, or empty for any count.
     */
    fun getArgCount() = argCount
    /**
     * Get the minimum argument count.
     *
     * @return The minimum.
     */
    fun getMinArgCount() = minArgCount
    /**
     * Get whether the function always gives the same result for the same arguments.
     *
     * @return If deterministic.
     */
    fun isDeterministic() = deterministic
    /**
     * Get the dedicated opcode.
     *
     * @return The opcode, or null if called directly.
     */
    fun getOpcode() = opcode
    /**
     * Call the function body.
     *
     * @param values The arguments.
     * @return The result.
     */
    fun call(values: DoubleArray) = function.applyAsDouble(values)
}
