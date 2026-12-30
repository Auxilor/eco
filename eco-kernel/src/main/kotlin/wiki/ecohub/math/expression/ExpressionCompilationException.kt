package wiki.ecohub.math.expression

/**
 * Thrown when an expression fails to compile.
 *
 * @param message    The message.
 * @property expression The expression that failed to compile.
 * @property position   The character offset at which compilation failed.
 * @see ExpressionEnvironment.compileOrThrow
 */
open class ExpressionCompilationException(
    message: String,
    /**
     * The expression that failed to compile.
     */
    val expression: String,
    /**
     * The character offset within the expression at which compilation failed, or -1 if unknown.
     */
    val position: Int
) : RuntimeException(message)
