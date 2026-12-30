package wiki.ecohub.math.expression.parse

/**
 * A parsed element of an expression.
 */
interface Token {
    /**
     * Get the kind of this token.
     *
     * @return The token type.
     */
    fun getType(): TokenType
}
