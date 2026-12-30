package wiki.ecohub.math

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.math.expression.ExpressionEnv
import wiki.ecohub.math.expression.parse.ExpressionParser

internal class ArgumentPoolingTests {

    @Test
    @DisplayName("argument array is reused across calls")
    fun `argument array reused across`() {
        val seen = ArrayList<DoubleArray>()
        val env = ExpressionEnv()
        env.addFunction("record", 2) { args ->
            seen.add(args)
            args[0] + args[1]
        }

        val expr = ExpressionParser("record(1, 2)", env).parse()
        expr.evaluate()
        expr.evaluate()
        expr.evaluate()

        Assertions.assertEquals(3, seen.size)
        Assertions.assertSame(seen[0], seen[1], "Pooled array must be the same instance")
        Assertions.assertSame(seen[1], seen[2], "Pooled array must be the same instance")
    }

    @Test
    @DisplayName("nested same-arity calls do not corrupt each other")
    fun `nested same-arity calls do not`() {
        val env = ExpressionEnv()
        env.addFunction("mult", 2) { it[0] * it[1] }
        Assertions.assertEquals(
            96.0,
            ExpressionParser("mult(2, mult(4, mult(3, 4)))", env).parse().evaluate()
        )
    }

    @Test
    @DisplayName("different arities get different arrays")
    fun `different arities get`() {
        val env = ExpressionEnv()
        env.addFunction("two", 2) { it.size.toDouble() }
        env.addFunction("three", 3) { it.size.toDouble() }
        Assertions.assertEquals(2.0, ExpressionParser("two(1, 2)", env).parse().evaluate())
        Assertions.assertEquals(3.0, ExpressionParser("three(1, 2, 3)", env).parse().evaluate())
    }

    @Test
    @DisplayName("zero-argument function still works")
    fun `zero-argument function works`() {
        val env = ExpressionEnv()
        env.addFunction("four", 0) { 4.0 }
        Assertions.assertEquals(4.0, ExpressionParser("four()", env).parse().evaluate())
    }
}
