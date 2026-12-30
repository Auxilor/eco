package wiki.ecohub.math.expression.parse

import java.util.function.DoubleBinaryOperator
import kotlin.math.pow

private const val POWER_PRECEDENCE = 5
private const val PRODUCT_PRECEDENCE = 4
private const val SUM_PRECEDENCE = 3
private const val SCIENTIFIC_BASE = 10.0

/**
 * An infix operator. Comparison and boolean operators return 1 for true and 0 for false.
 *
 * @param symbol The symbol.
 * @param priority The priority; higher binds tighter.
 * @param operation The operation.
 */
enum class BinaryOperator(
    private val symbol: String,
    private val priority: Int,
    private val operation: DoubleBinaryOperator
) : Token {
    /** Boolean or. */
    BOOLEAN_OR("|", 0, DoubleBinaryOperator { a, b -> if (a == 1.0 || b == 1.0) 1.0 else 0.0 }),
    /** Boolean or, alternative symbol. */
    BOOLEAN_OR_ALT("||", 0, DoubleBinaryOperator { a, b -> if (a == 1.0 || b == 1.0) 1.0 else 0.0 }),
    /** Boolean and. */
    BOOLEAN_AND("&", 0, DoubleBinaryOperator { a, b -> if (a == 1.0 && b == 1.0) 1.0 else 0.0 }),
    /** Boolean and, alternative symbol. */
    BOOLEAN_AND_ALT("&&", 0, DoubleBinaryOperator { a, b -> if (a == 1.0 && b == 1.0) 1.0 else 0.0 }),
    /** Greater than. */
    GREATER_THAN(">", 1, DoubleBinaryOperator { a, b -> if (a > b) 1.0 else 0.0 }),
    /** Less than. */
    LESS_THAN("<", 1, DoubleBinaryOperator { a, b -> if (a < b) 1.0 else 0.0 }),
    /** Equal to. */
    EQUAL_TO("=", 1, DoubleBinaryOperator { a, b -> if (a == b) 1.0 else 0.0 }),
    /** Equal to, alternative symbol. */
    EQUAL_TO_ALT("==", 1, DoubleBinaryOperator { a, b -> if (a == b) 1.0 else 0.0 }),
    /** Not equal to. */
    NOT_EQUAL_TO("!=", 1, DoubleBinaryOperator { a, b -> if (a != b) 1.0 else 0.0 }),
    /** Greater than or equal to. */
    GREATER_THAN_OR_EQUAL_TO(">=", 1, DoubleBinaryOperator { a, b -> if (a >= b) 1.0 else 0.0 }),
    /** Less than or equal to. */
    LESS_THAN_OR_EQUAL_TO("<=", 1, DoubleBinaryOperator { a, b -> if (a <= b) 1.0 else 0.0 }),
    /** Exponent. Right associative. */
    EXPONENT("^", POWER_PRECEDENCE, DoubleBinaryOperator { a, b -> a.pow(b) }),
    /** Multiplication. */
    MULTIPLY("*", PRODUCT_PRECEDENCE, DoubleBinaryOperator { a, b -> a * b }),
    /** Division. */
    DIVIDE("/", PRODUCT_PRECEDENCE, DoubleBinaryOperator { a, b -> a / b }),
    /** Remainder. */
    MODULUS("%", PRODUCT_PRECEDENCE, DoubleBinaryOperator { a, b -> a % b }),
    /** Addition. */
    ADD("+", SUM_PRECEDENCE, DoubleBinaryOperator { a, b -> a + b }),
    /** Subtraction. */
    SUBTRACT("-", SUM_PRECEDENCE, DoubleBinaryOperator { a, b -> a - b }),
    /** Scientific notation: `a E b` is a times 10 to the power b. Right associative. */
    SCIENTIFIC_NOTATION("E", POWER_PRECEDENCE, DoubleBinaryOperator { a, b -> a * SCIENTIFIC_BASE.pow(b) });

    override fun getType() = TokenType.BINARY_OPERATOR
    /**
     * Get the symbol.
     *
     * @return The symbol.
     */
    fun getSymbol() = symbol
    /**
     * Get the operation.
     *
     * @return The operation.
     */
    fun getOperation() = operation
    /**
     * Get the priority; higher binds tighter.
     *
     * @return The priority.
     */
    fun getPriority() = priority
    /**
     * Get whether this operator is right associative.
     *
     * @return If right associative.
     */
    fun isRightAssociative() = this == EXPONENT || this == SCIENTIFIC_NOTATION
    override fun toString() = symbol
}
