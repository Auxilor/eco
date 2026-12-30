package wiki.ecohub.math.expression.function

import wiki.ecohub.math.expression.ExpressionEnv
import wiki.ecohub.math.randDouble
import java.util.OptionalInt
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.truncate

private const val TERNARY_ARGS = 3
private const val REMAP_ARGS = 5
private const val SMOOTHSTEP_FACTOR = 3.0

/**
 * Registers every default function into [env].
 *
 * Called from [ExpressionEnv]'s constructor, so both the placeholder-driven `NumberUtils` path and
 * the public expression environment API gain these.
 *
 * Implementation notes:
 * - `env.addFunction(Function("min", OptionalInt.empty(), minArgCount = 1) ...`: Variadic reductions. At least one argument required; zero is a compilation error.
 * - `env.addFunction`: Randomness. Lowered to OP_RAND2; the lambda is the tree-walk fallback only.
 * - `env.addFunction(Function("clamp", OptionalInt.of(TERNARY_ARGS), minArgCount = TERNARY_ARGS)`: Shaping
 * - `env.addFunction(Function("exp", OptionalInt.of(1), minArgCount = 1) { ...`: Core maths
 * - `env.addFunction(Function("if", OptionalInt.of(TERNARY_ARGS), minArgCount = TERNARY_ARGS)`: Conditionals. `if` evaluates all three arguments eagerly - arguments are emitted before the
 *   call, so there is no short-circuit - and treats any non-zero condition as true.
 */
internal fun registerBuiltins(env: ExpressionEnv) {
    env.addFunction(Function("min", OptionalInt.empty(), minArgCount = 1) { args ->
        var m = args[0]
        for (i in 1 until args.size) m = min(a = m, b = args[i])
        m
    })
    env.addFunction(Function("max", OptionalInt.empty(), minArgCount = 1) { args ->
        var m = args[0]
        for (i in 1 until args.size) m = max(a = m, b = args[i])
        m
    })

    env.addFunction(
        Function(
            "random",
            OptionalInt.of(2),
            deterministic = false,
            minArgCount = 2,
            opcode = BuiltinOpcode.RANDOM_RANGE
        ) { randDouble(min = it[0], max = it[1]) }
    )

    env.addFunction(Function("clamp", OptionalInt.of(TERNARY_ARGS), minArgCount = TERNARY_ARGS) {
        max(a = it[1], min(a = it[2], b = it[0]))
    })
    env.addFunction(Function("lerp", OptionalInt.of(TERNARY_ARGS), minArgCount = TERNARY_ARGS) {
        it[0] + (it[1] - it[0]) * it[2]
    })
    env.addFunction(Function("smoothstep", OptionalInt.of(TERNARY_ARGS), minArgCount = TERNARY_ARGS) { element ->
        val t = max(a = 0.0, min(a = 1.0, b = (element[2] - element[0]) / (element[1] - element[0])))
        t * t * (SMOOTHSTEP_FACTOR - 2.0 * t)
    })
    env.addFunction(Function("remap", OptionalInt.of(REMAP_ARGS), minArgCount = REMAP_ARGS) {
        remap(value = it[0], inMin = it[1], inMax = it[2], outMin = it[3], outMax = it[4])
    })

    env.addFunction(Function("exp", OptionalInt.of(1), minArgCount = 1) { exp(it[0]) })
    env.addFunction(Function("log10", OptionalInt.of(1), minArgCount = 1) { log10(it[0]) })
    env.addFunction(Function("log2", OptionalInt.of(1), minArgCount = 1) { ln(it[0]) / LN_2 })
    env.addFunction(Function("sign", OptionalInt.of(1), minArgCount = 1) { sign(it[0]) })
    env.addFunction(Function("trunc", OptionalInt.of(1), minArgCount = 1) { truncate(it[0]) })
    env.addFunction(Function("atan2", OptionalInt.of(2), minArgCount = 2) { atan2(y = it[0], x = it[1]) })
    env.addFunction(Function("hypot", OptionalInt.of(2), minArgCount = 2) { hypot(x = it[0], y = it[1]) })
    env.addFunction(Function("pow", OptionalInt.of(2), minArgCount = 2) { Math.pow(it[0], it[1]) })

    env.addFunction(Function("if", OptionalInt.of(TERNARY_ARGS), minArgCount = TERNARY_ARGS) {
        if (it[0] != 0.0) it[1] else it[2]
    })
    env.addFunction(Function("step", OptionalInt.of(2), minArgCount = 2) {
        if (it[1] < it[0]) 0.0 else 1.0
    })
}

private val LN_2 = ln(2.0)

private fun remap(value: Double, inMin: Double, inMax: Double, outMin: Double, outMax: Double): Double =
    outMin + (value - inMin) * (outMax - outMin) / (inMax - inMin)
