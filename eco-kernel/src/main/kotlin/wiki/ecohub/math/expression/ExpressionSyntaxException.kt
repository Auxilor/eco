package wiki.ecohub.math.expression

import wiki.ecohub.math.expression.parse.ExpressionParser

/**
 * Thrown when an expression cannot be parsed.
 *
 * When a parser is given, the message also shows the input with a caret under the cursor position.
 *
 * @param parser The parser that failed, or null.
 * @param message The detail message.
 */
class ExpressionSyntaxException(
    parser: ExpressionParser?,
    message: String
): RuntimeException(generateMessage(parser, message)) {

    /**
     * Builds the exception message.
     */
    companion object {
        private fun generateMessage(parser: ExpressionParser?, message: String): String =
            if (parser == null) {
                message
            } else {
                "$message:\n${parser.input}\n${" ".repeat(parser.cursor)}^"
            }
    }

}
