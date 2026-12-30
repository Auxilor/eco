package wiki.ecohub.math.expression

import wiki.ecohub.math.expression.function.Function
import wiki.ecohub.math.expression.function.registerBuiltins
import wiki.ecohub.math.expression.parse.BinaryOperator
import wiki.ecohub.math.expression.parse.CharTree
import wiki.ecohub.math.expression.parse.Constant
import wiki.ecohub.math.expression.parse.Token
import wiki.ecohub.math.expression.parse.UnaryOperator
import wiki.ecohub.math.expression.parse.Value
import wiki.ecohub.math.expression.parse.Variable
import java.util.Collections
import java.util.OptionalInt
import java.util.function.ToDoubleFunction

/**
 * The parsing environment for expressions: the operators, constants, variables and functions the parser recognises.
 *
 * Built-in operators, constants and functions are registered on construction.
 */
class ExpressionEnv {
    private val binaryOperators: CharTree<BinaryOperator> = CharTree()
    private val leadingOperators: CharTree<Token> = CharTree()
    private val values: CharTree<Value> = CharTree()
    private val functionNames: MutableSet<String> = Collections.synchronizedSet(LinkedHashSet())

    private var varCount = 0

    init {
        for (operator in BinaryOperator.entries) {
            binaryOperators.set(operator.getSymbol(), operator)
        }
        for (operator in UnaryOperator.entries) {
            leadingOperators.set(operator.getSymbol(), operator)
        }
        for (constant in Constant.entries) {
            values.set(constant.toString(), constant)
        }
        registerBuiltins(this)
    }

    private fun checkName(name: String?) {
        require(!name.isNullOrEmpty()) { "Identifier cannot be empty or null" }
    }

    /**
     * Register a function.
     *
     * @param function The function.
     * @return This environment.
     * @throws IllegalArgumentException If the name is empty.
     */
    fun addFunction(function: Function): ExpressionEnv {
        val name = function.getName()
        checkName(name)
        leadingOperators.set(name, function)
        functionNames.add(name)
        return this
    }

    /**
     * Set the variable names, in positional order.
     *
     * @param names The variable names.
     * @return This environment.
     * @throws IllegalArgumentException If a name is empty.
     */
    fun setVariableNames(vararg names: String): ExpressionEnv = setVariableNames(names.asList())

    /**
     * Set the variable names, in positional order.
     *
     * @param names The variable names.
     * @return This environment.
     * @throws IllegalArgumentException If a name is empty.
     */
    fun setVariableNames(names: List<String>): ExpressionEnv {
        varCount = names.size
        for (i in names.indices) {
            checkName(names[i])
            values.set(names[i], Variable(i))
        }
        return this
    }

    /**
     * Register a function with a fixed argument count.
     *
     * @param name The function name.
     * @param argCount The number of arguments.
     * @param func The function body.
     * @return This environment.
     */
    fun addFunction(name: String, argCount: Int, func: ToDoubleFunction<DoubleArray>): ExpressionEnv {
        addFunction(Function(name, OptionalInt.of(argCount), function = func))
        return this
    }

    /**
     * Register a function that takes any number of arguments.
     *
     * @param name The function name.
     * @param func The function body.
     * @return This environment.
     */
    fun addFunction(name: String, func: ToDoubleFunction<DoubleArray>): ExpressionEnv {
        addFunction(Function(name, OptionalInt.empty(), function = func))
        return this
    }

    /**
     * Get the leading operators: unary operators and functions, keyed by symbol or name.
     *
     * @return The leading operators.
     */
    fun getLeadingOperators(): CharTree<Token> = leadingOperators
    /**
     * Get the binary operators, keyed by symbol.
     *
     * @return The binary operators.
     */
    fun getBinaryOperators(): CharTree<BinaryOperator> = binaryOperators
    /**
     * Get the named values: constants and variables.
     *
     * @return The values.
     */
    fun getValues(): CharTree<Value> = values
    /**
     * Get the number of variables.
     *
     * @return The variable count.
     */
    fun getVariableCount(): Int = varCount

    /** Every function name currently registered, built-in or custom. */
    fun getFunctionNames(): Set<String> = functionNames

    /**
     * Holds the reserved names.
     */
    companion object {
        /**
         * Names that can never be used for a custom function: every unary operator symbol and every
         * constant. Built-in function names are not listed here — read them from a fresh
         * [ExpressionEnv] with [getFunctionNames].
         */
        val RESERVED_NAMES: Set<String> = buildSet {
            for (operator in UnaryOperator.entries) add(operator.getSymbol())
            for (constant in Constant.entries) add(constant.toString())
        }
    }
}
