package wiki.ecohub.math.expression.parse

/**
 * The kind of a parsed [Token].
 */
enum class TokenType {
    /** A unary operator. */
    UNARY_OPERATOR,
    /** A binary operator. */
    BINARY_OPERATOR,
    /** A literal number or constant. */
    LITERAL_VALUE,
    /** A variable. */
    VARIABLE,
    /** A binary operation. */
    BINARY_OPERATION,
    /** A unary operation. */
    UNARY_OPERATION,
    /** A function argument list. */
    ARGUMENT_LIST,
    /** A function. */
    FUNCTION,
    /** A function call. */
    FUNCTION_CALL;
}
