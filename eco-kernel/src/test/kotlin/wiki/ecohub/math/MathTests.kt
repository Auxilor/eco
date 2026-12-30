package wiki.ecohub.math

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.math.expression.EcoCompiledExpression
import wiki.ecohub.math.expression.ExpressionEnv
import wiki.ecohub.math.expression.ExpressionEvaluationException
import wiki.ecohub.math.expression.ExpressionSyntaxException
import wiki.ecohub.math.expression.parse.ExpressionParser
import java.util.function.ToDoubleFunction
import kotlin.math.max

internal class MathTests {

    @Test
    fun constantTest() {
        Assertions.assertEquals(Math.PI, eval("pi"), DELTA, "Pi equality")
        Assertions.assertEquals(Math.E, eval("e"), DELTA, "Euler's constant equality")
        Assertions.assertEquals(1.0, eval("true"), DELTA, "True equal to 1")
        Assertions.assertEquals(0.0, eval("false"), DELTA, "False equal to 0")
        Assertions.assertEquals(-1.0, eval("-1"), "Negation operator")
    }

    @Test
    fun basicOperationTest() {
        Assertions.assertEquals(2.0, eval("1+1"), "Simple addition")
        Assertions.assertEquals(2.0, eval("1 + 1"), "Simple expression with whitespace")
        Assertions.assertEquals(2.0, eval("            1      +       1       "), "Lots of whitespace")
        Assertions.assertEquals(8.0, eval("2^3"), "Simple exponent test")
        Assertions.assertEquals(10.0, eval("15 - 5"), "Simple subtraction test")
        Assertions.assertEquals(2.0, eval("1--1"), "Subtraction and negate operator")
        Assertions.assertEquals(2.0, eval("    1     --    1"), "Somewhat confusing whitespace")
        Assertions.assertEquals(5.0, eval("10 / 2"), "Asymmetric operator")
    }

    @Test
    fun complexOperationTest() {
        Assertions.assertEquals(9.0, eval("6/2*(1+2)"), "Order of operations")
        Assertions.assertEquals(5.0, eval("6/2*1+2"), "Order of operations 2")
        Assertions.assertEquals(1.0, eval("tan(atan(cos(acos(sin(asin(1))))))"), DELTA, "Trig functions")
        Assertions.assertEquals(
            402_193.3186140596,
            eval("6.5*7.8^2.3 + (3.5^3+7/2)^3 -(5*4/(2-3))*4 + 6.5*7.8^2.3 + (3.5^3+7/2)^3 -(5*4/(2-3))*4 + 6.5*7.8^2.3 + (3.5^3+7/2)^3 -(5*4/(2-3))*4 + 6.5*7.8^2.3 + (3.5^3+7/2)^3 -(5*4/(2-3))*4"),
            DELTA,
            "Large expression"
        )
        Assertions.assertEquals(-5.0, eval("1-(2)*3"), DELTA, "Weird syntax")
        Assertions.assertEquals(1.0, eval("--1"), "Adjacent operators")
    }

    @Test
    fun booleanLogicTest() {
        Assertions.assertEquals(1.0, eval("true & true"), "Boolean and")
        Assertions.assertEquals(1.0, eval("true | false"), "Boolean or")
        Assertions.assertEquals(0.0, eval("true & (true & false | false)"), "More complex boolean expression")
        Assertions.assertEquals(1.0, eval("1 = 1 & 3 = 3"), "Arithmetic comparisons")
        Assertions.assertEquals(1.0, eval("1 != 2 & 3 != 4"), "Using !=")
    }

    @Test
    fun syntaxTest() {
        Assertions.assertThrows(
            ExpressionSyntaxException::class.java,
            { compile("(") },
            "Lone opening paren"
        )
        Assertions.assertThrows(
            ExpressionSyntaxException::class.java,
            { compile(")") },
            "Lone closing paren"
        )
        Assertions.assertThrows(
            ExpressionSyntaxException::class.java,
            { compile("1 1") },
            "No operator"
        )
        Assertions.assertThrows(
            ExpressionSyntaxException::class.java,
            { compile("+") },
            "Only operator"
        )
    }

    @Test
    fun variableTest() {
        val env = ExpressionEnv()
        env.setVariableNames("x", "y")
        Assertions.assertEquals(33.0, compile("x * y", env).evaluate(11.0, 3.0), "Multiplying named variables")
        Assertions.assertThrows(
            ExpressionEvaluationException::class.java,
            { compile("x * y", env).evaluate(1.0) },
            "Too few values"
        )
        Assertions.assertThrows(
            ExpressionEvaluationException::class.java
        ) { compile("x", env).evaluate() }
    }

    @Test
    fun functionTest() {
        val env = ExpressionEnv()
        env.addFunction("mult", 2) { d: DoubleArray? -> d!![0] * d[1] }
        env.addFunction("four", 0) { _: DoubleArray? -> 4.0 }
        Assertions.assertEquals(45.0, compile("mult(15, 3)", env).evaluate(), "Basic function")
        Assertions.assertEquals(96.0, compile("mult(2, mult(4, mult(3, 4)))", env).evaluate(), "Nested functions")
        Assertions.assertEquals(4.0, compile("four()", env).evaluate(), "No-argument function")
        Assertions.assertThrows(
            ExpressionSyntaxException::class.java,
            { compile("mult", env) },
            "No argument list"
        )
        Assertions.assertThrows(
            ExpressionSyntaxException::class.java,
            { compile("mult(1)", env) },
            "Not enough arguments"
        )
        Assertions.assertThrows(
            ExpressionSyntaxException::class.java,
            { compile("mult()", env) },
            "Not enough arguments"
        )
        Assertions.assertThrows(
            ExpressionSyntaxException::class.java,
            { compile("mult(1, 2, 3)", env) },
            "Too many arguments"
        )
    }

    @Test
    fun variableArgsFunctionTest() {
        val env = ExpressionEnv()
        env.addFunction("sum") { values: DoubleArray? -> values?.sum() ?: 0.0 }
        env.addFunction("max", ToDoubleFunction { values: DoubleArray? -> values?.maxOrNull() ?: 0.0 })
        env.addFunction("min", ToDoubleFunction { values: DoubleArray? -> values?.minOrNull() ?: 0.0 })
        env.addFunction("avg", ToDoubleFunction { values: DoubleArray? ->
            if (values == null || values.isEmpty()) 0.0 else values.average()
        })
        Assertions.assertEquals(0.0, compile("sum()", env).evaluate(), DELTA)
        Assertions.assertEquals(6.0, compile("sum(1, 2, 3)", env).evaluate(), DELTA)
        Assertions.assertEquals(10.0, compile("sum(1, 2, 3, 4)", env).evaluate(), DELTA)
        Assertions.assertEquals(-1.0, compile("sum(1, 2, -4)", env).evaluate(), DELTA)
        Assertions.assertEquals(5.0, compile("max(1, 5, 3)", env).evaluate(), DELTA)
        Assertions.assertEquals(2.0, compile("max(1, 2, -3)", env).evaluate(), DELTA)
        Assertions.assertEquals(-1.0, compile("max(-1, -2, -3)", env).evaluate(), DELTA)
        Assertions.assertEquals(-3.0, compile("max(-3)", env).evaluate(), DELTA)
        Assertions.assertEquals(
            83_080.0,
            compile("max( 0.0, (378044 * 100 / 100.0 - 294964) * 1.0 ) - 0.0", env).evaluate(),
            DELTA
        )
        Assertions.assertEquals(0.0, compile("max()", env).evaluate(), DELTA)
        Assertions.assertEquals(1.0, compile("min(1, 5, 3)", env).evaluate(), DELTA)
        Assertions.assertEquals(-5.0, compile("min(-1, -5, 0)", env).evaluate(), DELTA)
        Assertions.assertEquals(-3.0, compile("min(-3)", env).evaluate(), DELTA)
        Assertions.assertEquals(0.0, compile("min()", env).evaluate(), DELTA)
        Assertions.assertEquals(2.5, compile("avg(1, 2, 3, 4)", env).evaluate(), DELTA)
        Assertions.assertEquals(-10.0, compile("avg(-10)", env).evaluate(), DELTA)
        Assertions.assertEquals(10.0, compile("avg(10)", env).evaluate(), DELTA)
        Assertions.assertEquals(0.0, compile("avg()", env).evaluate(), DELTA)
    }

    /**
     * Implementation notes:
     * - `Assertions.assertEquals(512.0, eval("2^3^2"), "Chained exponent right-...`: ^ must be right-associative: 2^3^2 = 2^(3^2) = 2^9 = 512, not (2^3)^2 = 64
     */
    @Test
    fun rightAssociativityTest() {
        Assertions.assertEquals(512.0, eval("2^3^2"), "Chained exponent right-associativity")
        Assertions.assertEquals(512.0, eval("2 ^ 3 ^ 2"), "Chained exponent right-associativity with spaces")
        Assertions.assertEquals(8.0, eval("2^3"), "Single exponent unaffected")
    }

    /**
     * Implementation notes:
     * - `Assertions.assertEquals(3.0, eval("10 - 4 - 3"), "Subtraction: (10-4)-...`: All non-exponent operators must be left-associative
     */
    @Test
    fun leftAssociativityTest() {
        Assertions.assertEquals(3.0, eval("10 - 4 - 3"), "Subtraction: (10-4)-3=3, not 10-(4-3)=9")
        Assertions.assertEquals(2.0, eval("16 / 4 / 2"), "Division: (16/4)/2=2, not 16/(4/2)=8")
        Assertions.assertEquals(2.0, eval("100 / 10 / 5"), "Chained division")
    }

    @Test
    fun rootingTest() {
        Assertions.assertEquals(2.0, eval("sqrt(4)"), "Square Rooting")
        Assertions.assertEquals(2.0, eval("cbrt(8)"), "Cube Rooting")
    }

    @Test
    fun scientificNotationTest() {
        Assertions.assertEquals(2E7, eval("2E7"), DELTA)
    }

    @Test
    fun noInlineRandomTest() {
        val expr: EcoCompiledExpression = compile("rand1000000")
        Assertions.assertNotEquals(expr.evaluate(), expr.evaluate())
    }

    @Test
    fun inlineTest() {
        Assertions.assertEquals("6.0", compile("1 + 2 + 3").toString())
        Assertions.assertEquals("-1.0", compile("-1").toString())
        Assertions.assertEquals("1.0", compile("--1").toString())
    }

    @Test
    @DisplayName("large expression with custom function test")
    fun `large expression custom`() {
        val env = ExpressionEnv()
        env.addFunction("max", 2) { d: DoubleArray? -> max(a = d!![0], b = d[1]) }
        val expr = "max( 0.0, (378044 * 100 / 100.0 - 294964) * 1.0 ) - 0.0"
        val compiled: EcoCompiledExpression = compile(expr, env)
        Assertions.assertEquals(83_080.0, compiled.evaluate())
    }

    companion object {
        private const val DELTA = 1e-7

        private fun compile(expr: String): EcoCompiledExpression = ExpressionParser(
            input = expr,
            environment = ExpressionEnv()
        ).parse()

        private fun compile(expr: String, env: ExpressionEnv): EcoCompiledExpression = ExpressionParser(
            input = expr,
            environment = env
        ).parse()

        private fun eval(expr: String): Double = compile(expr = expr).evaluate()
    }

}
