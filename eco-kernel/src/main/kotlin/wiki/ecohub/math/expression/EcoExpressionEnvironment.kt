package wiki.ecohub.math.expression

import wiki.ecohub.math.expression.parse.ExpressionParser
import wiki.ecohub.util.attempt
import wiki.ecohub.math.expression.ExpressionCompilationException as PublicCompilationException

/**
 * Adapts the internal [ExpressionEnv] to the public [ExpressionEnvironment] contract.
 *
 * The wrapped environment is never mutated after construction, so this is safe to share across
 * threads: [ExpressionParser] holds all per-compilation state.
 */
class EcoExpressionEnvironment(
    private val env: ExpressionEnv
) : ExpressionEnvironment {

    override fun compile(expression: String): CompiledExpression? =
        attempt { ExpressionParser(expression, env).parse() }.getOrNull()

    override fun compileOrThrow(expression: String): CompiledExpression {
        val parser = ExpressionParser(expression, env)
        return attempt { parser.parse() }.getOrElse { e ->
            throw PublicCompilationException(
                e.message ?: "Failed to compile expression",
                expression,
                parser.cursor
            )
        }
    }
}
