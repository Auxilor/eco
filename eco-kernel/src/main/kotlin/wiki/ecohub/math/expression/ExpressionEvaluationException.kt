package wiki.ecohub.math.expression

/**
 * Thrown when a compiled expression cannot be evaluated, such as when too few variable values are given.
 *
 * @param message The detail message.
 */
class ExpressionEvaluationException(message: String) : IllegalArgumentException(message)
