package wiki.ecohub.math

import wiki.ecohub.math.expression.CompiledExpression

/**
 * A source of pseudorandom numbers used when evaluating a [CompiledExpression].
 *
 * Supply a seeded implementation to obtain reproducible results from expressions containing
 * `rand` or `random`.
 */
fun interface RandomSource {
    /**
     * Get the next pseudorandom value.
     *
     * Implementations must return a value in the range `[0, 1)`. Implementations need not be
     * thread-safe; a caller that shares a stateful source across threads is responsible for the
     * consequences, and reproducibility is not guaranteed in that case.
     *
     * @return The next value, in `[0, 1)`.
     */
    fun nextDouble(): Double
}
