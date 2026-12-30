package wiki.ecohub.math.expression.parse

import wiki.ecohub.math.FastNumberParsing
import wiki.ecohub.math.expression.EcoCompiledExpression
import wiki.ecohub.math.expression.ExpressionEnv
import wiki.ecohub.math.expression.ExpressionSyntaxException
import wiki.ecohub.math.expression.function.ArgumentList
import wiki.ecohub.math.expression.function.Function
import wiki.ecohub.math.expression.function.FunctionCall
import java.util.OptionalInt

/**
 * A recursive descent parser for one expression.
 *
 * @property input The expression text.
 * @param environment The operators, values and functions to recognise.
 */
class ExpressionParser(val input: String, private val environment: ExpressionEnv) {
    /**
     * The index of the next character to read.
     */
    var cursor: Int = 0

    /**
     * Get the character at the cursor without consuming it.
     *
     * @return The character.
     */
    fun peek() = input[cursor]
    /**
     * Consume the character at the cursor.
     *
     * @return The character.
     */
    fun advance() = input[cursor++]
    /**
     * Move the cursor forward by one.
     */
    fun advanceCursor() { cursor++ }
    /**
     * Get whether the whole input has been consumed.
     *
     * @return If at the end.
     */
    fun isAtEnd() = cursor >= input.length

    /**
     * Consume a character, failing if it is not the expected one.
     *
     * @param c The expected character.
     * @throws ExpressionSyntaxException If the next character differs or the input has ended.
     */
    fun expectChar(c: Char) {
        if (isAtEnd() || advance() != c) {
            throw ExpressionSyntaxException(this, "Expected '$c'")
        }
    }

    private fun error(msg: String): Nothing {
        throw ExpressionSyntaxException(this, msg)
    }

    private fun whitespace(): Boolean {
        while (!isAtEnd() && input[cursor].isWhitespace()) cursor++
        return true
    }

    private fun parseExpression(): Value {
        if (isAtEnd()) error("Expected expression")
        val first = parseTerm()
        if (isAtEnd() || peek() == ')' || peek() == ',') return first
        val tokens = ShuntingYard()
        tokens.addValue(first)
        while (whitespace() && !isAtExpressionEnd()) {
            val token = environment.getBinaryOperators().getWith(this)
                ?: error("Expected binary operator")
            tokens.addOperator(token)
            whitespace()
            tokens.addValue(parseTerm())
        }
        return tokens.finish()
    }

    private fun isAtExpressionEnd(): Boolean = isAtEnd() || peek() == ')' || peek() == ','

    private fun parseNestedExpression(): Value {
        expectChar('(')
        whitespace()
        val expression = parseExpression()
        expectChar(')')
        return expression
    }

    private fun parseTerm(): Value {
        return when (peek()) {
            in '0'..'9', '.' -> {
                parseLiteral()
            }

            '(' -> {
                parseNestedExpression()
            }

            else -> {
                val leadingOperator = environment.getLeadingOperators().getWith(this)
                if (leadingOperator != null) return parseLeadingOperation(leadingOperator)
                environment.getValues().getWith(this) ?: error("Expected value")
            }
        }
    }

    private fun parseLiteral(): LiteralValue {
        val start = cursor
        while (!isAtEnd()) {
            val c = peek()
            if (!c.isDigit() && c != '.') break
            advanceCursor()
        }
        return LiteralValue(FastNumberParsing.parseDouble(input, start, cursor))
    }

    private fun parseLeadingOperation(token: Token): Value {
        whitespace()
        return when (token) {
            is UnaryOperator -> {
                val term = parseTerm()
                if (token.isPure() && (term is LiteralValue || term is Constant)) {
                    LiteralValue(token.getOperation().applyAsDouble(term.getValue(EMPTY_VARS)))
                } else {
                    UnaryOperation(token, term)
                }
            }
            is Function -> {
                val args = parseArgumentList(token.getArgCount(), token.getMinArgCount())
                FunctionCall(token, args.getArguments())
            }
            else -> {
                error("Expected leading operation")
            }
        }
    }

    private fun parseArgumentList(args: OptionalInt, minArgs: Int): ArgumentList {
        expectChar('(')
        whitespace()
        val initialCapacity = if (args.isPresent) args.asInt else 0
        val list = ArrayList<Value>(initialCapacity)
        if (peek() == ')') {
            if (args.isPresent && args.asInt != 0) {
                error("Expected ${args.asInt} arguments")
            }
            if (minArgs > 0) {
                error("Expected at least $minArgs arguments but got 0")
            }
            advance()
            return ArgumentList(emptyArray())
        }
        list.add(parseExpression())
        whitespace()
        while (peek() == ',') {
            advance()
            whitespace()
            list.add(parseExpression())
            whitespace()
        }
        if (args.isPresent && list.size != args.asInt) {
            error("Expected ${args.asInt} arguments but got ${list.size}")
        }
        if (list.size < minArgs) {
            error("Expected at least $minArgs arguments but got ${list.size}")
        }
        expectChar(')')
        return ArgumentList(list.toTypedArray())
    }

    /**
     * Parse the whole input.
     *
     * @return The compiled expression.
     * @throws ExpressionSyntaxException If the input is not a valid expression.
     */
    fun parse(): EcoCompiledExpression {
        whitespace()
        val value = parseExpression()
        whitespace()
        if (!isAtEnd()) error("Dangling term")
        return EcoCompiledExpression(value, environment.getVariableCount())
    }

    /**
     * Shared constants.
     */
    companion object {
        private val EMPTY_VARS = DoubleArray(0)
    }
}
