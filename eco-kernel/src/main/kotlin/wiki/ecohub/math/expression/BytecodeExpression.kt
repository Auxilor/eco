package wiki.ecohub.math.expression

import wiki.ecohub.math.RandomSource
import wiki.ecohub.math.ThreadLocalRandomSource
import wiki.ecohub.math.expression.function.BuiltinOpcode
import wiki.ecohub.math.expression.function.Function
import wiki.ecohub.math.expression.function.FunctionCall
import wiki.ecohub.math.expression.parse.BinaryOperation
import wiki.ecohub.math.expression.parse.BinaryOperator
import wiki.ecohub.math.expression.parse.Constant
import wiki.ecohub.math.expression.parse.LiteralValue
import wiki.ecohub.math.expression.parse.UnaryOperation
import wiki.ecohub.math.expression.parse.UnaryOperator
import wiki.ecohub.math.expression.parse.Value
import wiki.ecohub.math.expression.parse.Variable
import wiki.ecohub.math.randomInRange
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh
import java.util.concurrent.ConcurrentHashMap

/**
 * An expression tree compiled to a flat opcode array and run on a small stack machine.
 *
 * Create instances with [compile]. Safe for concurrent use: each thread gets its own stack.
 */
class BytecodeExpression private constructor(
    private val opcodes: IntArray,
    private val constants: DoubleArray,
    private val functions: Array<Function>,
    stackSize: Int,
    /**
     * Whether the expression always gives the same result for the same variables.
     */
    val isDeterministic: Boolean
) {
    private val stack = ThreadLocal.withInitial { DoubleArray(stackSize) }
    private val argArrays = ThreadLocal.withInitial { ConcurrentHashMap<Int, DoubleArray>() }

    /**
     * Evaluate the expression using the thread-local random source.
     *
     * @param vars The variable values.
     * @return The result.
     */
    fun evaluate(vars: DoubleArray): Double = evaluate(vars, ThreadLocalRandomSource)

    /**
     * Evaluate the expression on a thread-local stack.
     *
     * @param vars The variable values.
     * @param random The random source for `rand` and `random`.
     * @return The result.
     */
    fun evaluate(vars: DoubleArray, random: RandomSource): Double {
        val stack = this.stack.get()
        val opcodes = this.opcodes
        val constants = this.constants
        var sp = -1
        var ip = 0

        while (ip < opcodes.size) {
            when (val opcode = opcodes[ip++]) {
                OP_CONST -> {
                    stack[++sp] = constants[opcodes[ip++]]
                }

                OP_VAR -> {
                    stack[++sp] = vars[opcodes[ip++]]
                }

                OP_CALL -> {
                    val function = functions[opcodes[ip++]]
                    val argCount = opcodes[ip++]
                    sp -= argCount
                    stack[sp + 1] = call(function, stack, firstArg = sp + 1, argCount)
                    sp++
                }

                OP_RAND -> {
                    stack[sp] = random.nextDouble() * stack[sp]
                }

                OP_RAND2 -> {
                    sp--
                    stack[sp] = randomInRange(random, min = stack[sp], max = stack[sp + 1])
                }

                in OP_NEG..OP_CBRT -> {
                    stack[sp] = applyUnary(opcode, stack[sp])
                }

                else -> {
                    sp--
                    stack[sp] = applyBinary(opcode, first = stack[sp], second = stack[sp + 1])
                }
            }
        }
        return stack[0]
    }

    private fun call(function: Function, stack: DoubleArray, firstArg: Int, argCount: Int): Double {
        val args = argArrays.get().getOrPut(argCount) { DoubleArray(argCount) }
        stack.copyInto(args, startIndex = firstArg, endIndex = firstArg + argCount)

        return function.call(args)
    }

    private fun applyUnary(opcode: Int, value: Double): Double =
        if (opcode < OP_ABS) applySignOrTrigonometry(opcode, value) else applyRounding(opcode, value)

    private fun applySignOrTrigonometry(opcode: Int, value: Double): Double = when (opcode) {
        OP_NEG -> -value
        OP_NOT -> if (value == 1.0) 0.0 else 1.0
        OP_SIN -> sin(value)
        OP_COS -> cos(value)
        OP_TAN -> tan(value)
        OP_SINH -> sinh(value)
        OP_COSH -> cosh(value)
        OP_TANH -> tanh(value)
        OP_ASIN -> asin(value)
        OP_ACOS -> acos(value)
        else -> atan(value)
    }

    private fun applyRounding(opcode: Int, value: Double): Double = when (opcode) {
        OP_ABS -> abs(value)
        OP_ROUND -> value.roundToInt().toDouble()
        OP_FLOOR -> floor(value)
        OP_CEIL -> ceil(value)
        OP_LOG -> ln(value)
        OP_SQRT -> sqrt(value)
        else -> cbrt(value)
    }

    private fun applyBinary(opcode: Int, first: Double, second: Double): Double =
        if (opcode < OP_GT) applyArithmetic(opcode, first, second) else truthValue(compare(opcode, first, second))

    private fun applyArithmetic(opcode: Int, first: Double, second: Double): Double = when (opcode) {
        OP_ADD -> first + second
        OP_SUB -> first - second
        OP_MUL -> first * second
        OP_DIV -> first / second
        OP_MOD -> first % second
        OP_POW -> first.pow(second)
        else -> first * 10.0.pow(second)
    }

    private fun compare(opcode: Int, first: Double, second: Double): Boolean = when (opcode) {
        OP_GT -> first > second
        OP_LT -> first < second
        OP_EQ -> first == second
        OP_NEQ -> first != second
        OP_GTE -> first >= second
        OP_LTE -> first <= second
        OP_AND -> first == 1.0 && second == 1.0
        else -> first == 1.0 || second == 1.0
    }

    private fun truthValue(isTrue: Boolean): Double = if (isTrue) 1.0 else 0.0

    /**
     * Opcodes and the compiler.
     */
    companion object {
        private const val OP_CONST = 0
        private const val OP_VAR = 1
        private const val OP_ADD = 2
        private const val OP_SUB = 3
        private const val OP_MUL = 4
        private const val OP_DIV = 5
        private const val OP_MOD = 6
        private const val OP_POW = 7
        private const val OP_SCI_NOT = 8
        private const val OP_NEG = 9
        private const val OP_NOT = 10
        private const val OP_SIN = 11
        private const val OP_COS = 12
        private const val OP_TAN = 13
        private const val OP_SINH = 14
        private const val OP_COSH = 15
        private const val OP_TANH = 16
        private const val OP_ASIN = 17
        private const val OP_ACOS = 18
        private const val OP_ATAN = 19
        private const val OP_ABS = 20
        private const val OP_ROUND = 21
        private const val OP_FLOOR = 22
        private const val OP_CEIL = 23
        private const val OP_LOG = 24
        private const val OP_SQRT = 25
        private const val OP_CBRT = 26
        private const val OP_RAND = 27
        private const val OP_GT = 28
        private const val OP_LT = 29
        private const val OP_EQ = 30
        private const val OP_NEQ = 31
        private const val OP_GTE = 32
        private const val OP_LTE = 33
        private const val OP_AND = 34
        private const val OP_OR = 35
        private const val OP_CALL = 36
        private const val OP_RAND2 = 37

        private val EMPTY_VARS = DoubleArray(0)

        private val BINARY_OPCODES: Map<BinaryOperator, Int> = mapOf(
            BinaryOperator.ADD to OP_ADD,
            BinaryOperator.SUBTRACT to OP_SUB,
            BinaryOperator.MULTIPLY to OP_MUL,
            BinaryOperator.DIVIDE to OP_DIV,
            BinaryOperator.MODULUS to OP_MOD,
            BinaryOperator.EXPONENT to OP_POW,
            BinaryOperator.SCIENTIFIC_NOTATION to OP_SCI_NOT,
            BinaryOperator.GREATER_THAN to OP_GT,
            BinaryOperator.LESS_THAN to OP_LT,
            BinaryOperator.EQUAL_TO to OP_EQ,
            BinaryOperator.EQUAL_TO_ALT to OP_EQ,
            BinaryOperator.NOT_EQUAL_TO to OP_NEQ,
            BinaryOperator.GREATER_THAN_OR_EQUAL_TO to OP_GTE,
            BinaryOperator.LESS_THAN_OR_EQUAL_TO to OP_LTE,
            BinaryOperator.BOOLEAN_AND to OP_AND,
            BinaryOperator.BOOLEAN_AND_ALT to OP_AND,
            BinaryOperator.BOOLEAN_OR to OP_OR,
            BinaryOperator.BOOLEAN_OR_ALT to OP_OR
        )

        private val UNARY_OPCODES: Map<UnaryOperator, Int> = mapOf(
            UnaryOperator.NEGATE to OP_NEG,
            UnaryOperator.NOT to OP_NOT,
            UnaryOperator.SIN to OP_SIN,
            UnaryOperator.COS to OP_COS,
            UnaryOperator.TAN to OP_TAN,
            UnaryOperator.SINH to OP_SINH,
            UnaryOperator.COSH to OP_COSH,
            UnaryOperator.TANH to OP_TANH,
            UnaryOperator.ASIN to OP_ASIN,
            UnaryOperator.ACOS to OP_ACOS,
            UnaryOperator.ATAN to OP_ATAN,
            UnaryOperator.ABS to OP_ABS,
            UnaryOperator.ROUND to OP_ROUND,
            UnaryOperator.FLOOR to OP_FLOOR,
            UnaryOperator.CEIL to OP_CEIL,
            UnaryOperator.LOG to OP_LOG,
            UnaryOperator.SQRT to OP_SQRT,
            UnaryOperator.CBRT to OP_CBRT,
            UnaryOperator.RAND to OP_RAND
        )

        /**
         * Compile an expression tree to bytecode.
         *
         * @param value The expression tree.
         * @return The compiled expression.
         */
        fun compile(value: Value): BytecodeExpression {
            val compiler = Compiler()
            compiler.emit(value)

            return compiler.build()
        }
    }

    private class Compiler {
        private val opcodes = ArrayDeque<Int>()
        private val constants = ArrayDeque<Double>()
        private val functions = ArrayDeque<Function>()
        private var depth = 0
        private var maxDepth = 0
        private var isDeterministic = true

        fun emit(value: Value) {
            when (value) {
                is LiteralValue -> emitConstant(value.value)
                is Constant -> emitConstant(value.getValue(EMPTY_VARS))
                is Variable -> emitVariable(value)
                is BinaryOperation -> emitBinary(value)
                is UnaryOperation -> emitUnary(value)
                is FunctionCall -> emitCall(value)
            }
        }

        fun build() = BytecodeExpression(
            opcodes.toIntArray(),
            constants.toDoubleArray(),
            functions.toTypedArray(),
            maxDepth,
            isDeterministic
        )

        private fun push() {
            depth++
            maxDepth = maxOf(a = maxDepth, b = depth)
        }

        private fun emitConstant(value: Double) {
            opcodes.add(OP_CONST)
            opcodes.add(constants.size)
            constants.add(value)
            push()
        }

        private fun emitVariable(variable: Variable) {
            opcodes.add(OP_VAR)
            opcodes.add(variable.index)
            push()
        }

        private fun emitBinary(operation: BinaryOperation) {
            emit(operation.first)
            emit(operation.second)
            opcodes.add(BINARY_OPCODES.getValue(operation.operator))
            depth--
        }

        private fun emitUnary(operation: UnaryOperation) {
            emit(operation.first)
            isDeterministic = isDeterministic && operation.operator.isPure()
            opcodes.add(UNARY_OPCODES.getValue(operation.operator))
        }

        private fun emitCall(call: FunctionCall) {
            val values = call.getValues()
            values.forEach { emit(it) }

            val function = call.getFunction()
            isDeterministic = isDeterministic && function.isDeterministic()

            if (function.getOpcode() == BuiltinOpcode.RANDOM_RANGE) {
                opcodes.add(OP_RAND2)
            } else {
                opcodes.add(OP_CALL)
                opcodes.add(functions.size)
                opcodes.add(values.size)
                functions.add(function)
            }

            depth -= values.size
            push()
        }
    }
}
