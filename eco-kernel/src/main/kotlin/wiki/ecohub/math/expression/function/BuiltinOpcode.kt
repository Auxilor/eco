package wiki.ecohub.math.expression.function

import java.util.function.ToDoubleFunction

/**
 * Marks a [Function] that the bytecode compiler lowers to a dedicated VM opcode rather than a
 * host call through `OP_CALL`.
 *
 * Used for built-ins that need machinery the [ToDoubleFunction] contract cannot
 * express — currently, access to the evaluation's `RandomSource`.
 */
enum class BuiltinOpcode {
    /** `random(min, max)` — two arguments, drawn from the evaluation's random source. */
    RANDOM_RANGE
}
