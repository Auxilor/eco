package wiki.ecohub.math.expression

import wiki.ecohub.math.RandomSource
import java.util.concurrent.ThreadLocalRandom

/**
 * An expression that has been compiled once and can be evaluated many times.
 *
 * Obtain instances from [ExpressionEnvironment.compile].
 *
 * Implementations are safe for unlimited concurrent use.
 */
interface CompiledExpression {
    /**
     * Evaluate the expression.
     *
     * Values are positional, in the order the variable names were declared with
     * [ExpressionEnvironment.Builder.variables].
     *
     * Randomness is drawn from a default source backed by
     * [ThreadLocalRandom].
     *
     * @param values The variable values.
     * @return The result.
     * @throws IllegalArgumentException If fewer than [getVariableCount] values are given.
     */
    fun evaluate(vararg values: Double): Double

    /**
     * Evaluate the expression, drawing any randomness from the given source.
     *
     * Supply a seeded source to obtain reproducible results from expressions containing
     * `rand` or `random`. Custom functions cannot reach this source; a custom function
     * that needs randomness must close over its own and be registered as non-deterministic.
     *
     * @param random The random source.
     * @param values The variable values.
     * @return The result.
     * @throws IllegalArgumentException If fewer than [getVariableCount] values are given.
     */
    fun evaluate(
        random: RandomSource,
        vararg values: Double
    ): Double

    /**
     * Get the number of variables this expression was compiled against.
     *
     * @return The variable count.
     */
    fun getVariableCount(): Int

    /**
     * Get whether this expression produces the same result for the same inputs.
     *
     * False if the expression contains `rand` or `random`, or calls any custom function
     * registered as non-deterministic. True otherwise.
     *
     * @return True if deterministic.
     */
    fun isDeterministic(): Boolean
}
