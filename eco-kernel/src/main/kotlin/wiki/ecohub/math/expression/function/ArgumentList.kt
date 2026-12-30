package wiki.ecohub.math.expression.function

import wiki.ecohub.math.expression.parse.Token
import wiki.ecohub.math.expression.parse.TokenType
import wiki.ecohub.math.expression.parse.Value

/**
 * A parenthesised list of function arguments.
 *
 * @param arguments The arguments.
 */
class ArgumentList(private val arguments: Array<Value>) : Token {
    override fun getType() = TokenType.ARGUMENT_LIST
    /**
     * Get the arguments.
     *
     * @return The arguments.
     */
    fun getArguments() = arguments
}
