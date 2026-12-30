package wiki.ecohub.math.expression.parse

import java.util.Locale

/**
 * A named constant that can be used in expressions.
 */
enum class Constant(private val value: Double) : Value {
    /** Pi. */
    PI(Math.PI),
    /** Euler's number. */
    E(Math.E),
    /** Boolean true, as 1. */
    TRUE(1.0),
    /** Boolean false, as 0. */
    FALSE(0.0);

    private val lowerName: String = name.lowercase(Locale.ROOT)

    override fun getType() = TokenType.LITERAL_VALUE
    override fun getValue(variableValues: DoubleArray) = value
    override fun getClone(): Value = this
    override fun toString() = lowerName
}
