package wiki.ecohub.math.expression.parse

import java.util.concurrent.ThreadLocalRandom
import java.util.function.DoubleUnaryOperator
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

/**
 * A prefix operator or single-argument function, such as `-`, `!` or `sin`.
 *
 * @param symbol The symbol or name.
 * @param operation The operation.
 * @param pure Whether the operation always gives the same result for the same input.
 */
enum class UnaryOperator(
    private val symbol: String,
    private val operation: DoubleUnaryOperator,
    private val pure: Boolean
) : Token {
    /** Negation. */
    NEGATE("-", DoubleUnaryOperator { d -> -d }),
    /** Logical not: 1 becomes 0, anything else becomes 1. */
    NOT("!", DoubleUnaryOperator { d -> if (d == 1.0) 0.0 else 1.0 }),
    /** Sine. */
    SIN("sin", DoubleUnaryOperator { d -> sin(d) }),
    /** Cosine. */
    COS("cos", DoubleUnaryOperator { d -> cos(d) }),
    /** Tangent. */
    TAN("tan", DoubleUnaryOperator { d -> tan(d) }),
    /** Hyperbolic sine. */
    SINH("sinh", DoubleUnaryOperator { d -> sinh(d) }),
    /** Hyperbolic cosine. */
    COSH("cosh", DoubleUnaryOperator { d -> cosh(d) }),
    /** Hyperbolic tangent. */
    TANH("tanh", DoubleUnaryOperator { d -> tanh(d) }),
    /** Arcsine. */
    ASIN("asin", DoubleUnaryOperator { d -> asin(d) }),
    /** Arccosine. */
    ACOS("acos", DoubleUnaryOperator { d -> acos(d) }),
    /** Arctangent. */
    ATAN("atan", DoubleUnaryOperator { d -> atan(d) }),
    /** Absolute value. */
    ABS("abs", DoubleUnaryOperator { d -> abs(d) }),
    /** Round to the nearest integer. */
    ROUND("round", DoubleUnaryOperator { d -> Math.round(d).toDouble() }),
    /** Round down. */
    FLOOR("floor", DoubleUnaryOperator { d -> floor(d) }),
    /** Round up. */
    CEIL("ceil", DoubleUnaryOperator { d -> ceil(d) }),
    /** Natural logarithm. */
    LOG("log", DoubleUnaryOperator { d -> ln(d) }),
    /** Square root. */
    SQRT("sqrt", DoubleUnaryOperator { d -> sqrt(d) }),
    /** Cube root. */
    CBRT("cbrt", DoubleUnaryOperator { d -> Math.cbrt(d) }),
    /** Random number from 0 up to the operand. Not pure. */
    RAND("rand", DoubleUnaryOperator { d -> ThreadLocalRandom.current().nextDouble() * d }, false);

    /**
     * Create a pure operator.
     *
     * @param symbol The symbol or name.
     * @param operation The operation.
     */
    constructor(symbol: String, operation: DoubleUnaryOperator) : this(symbol, operation, true)

    override fun getType() = TokenType.UNARY_OPERATOR
    /**
     * Get the operation.
     *
     * @return The operation.
     */
    fun getOperation() = operation
    /**
     * Get whether the operation always gives the same result for the same input.
     *
     * @return If pure.
     */
    fun isPure() = pure
    /**
     * Get the symbol or name.
     *
     * @return The symbol.
     */
    fun getSymbol() = symbol
    override fun toString() = symbol
}
