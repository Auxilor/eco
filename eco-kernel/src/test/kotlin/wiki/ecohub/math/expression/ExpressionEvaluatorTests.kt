package wiki.ecohub.math.expression

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderParser
import java.time.Duration
import kotlin.math.PI

internal class ExpressionEvaluatorTests {

    private lateinit var parser: PlaceholderParser
    private lateinit var evaluator: ExpressionEvaluator
    private val context = PlaceholderContext.EMPTY

    @BeforeEach
    fun setup() {
        parser = mockk()
        evaluator = ExpressionEvaluator(parser, 0L)
    }

    private fun stubPlaceholder(name: String, value: String) {
        every { parser.parseIndividualPlaceholders(match { name in it }, context) } answers {
            firstArg<Collection<String>>().map { placeholder -> if (placeholder == name) value else "0" }
        }
    }

    @Test
    @DisplayName("plain number bypasses placeholder lookup")
    fun `plain number bypasses`() {
        assertEquals(42.0, evaluator.evaluate("42", context))
    }

    @Test
    @DisplayName("single placeholder resolves correctly")
    fun `single placeholder resolves`() {
        stubPlaceholder(name = "%eco_level%", value = "5")
        assertEquals(10.0, evaluator.evaluate("%eco_level% * 2", context))
    }

    @Test
    @DisplayName("multiple placeholders resolve correctly")
    fun `multiple placeholders resolve`() {
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            firstArg<Collection<String>>().map { element ->
                when (element) {
                    "%eco_level%" -> "10"
                    "%eco_exp%" -> "50"
                    else -> "0"
                }
            }
        }
        assertEquals(500.0, evaluator.evaluate("%eco_level% * %eco_exp%", context))
    }

    @Test
    @DisplayName("non-numeric placeholder value is treated as zero")
    fun `non-numeric placeholder value`() {
        stubPlaceholder(name = "%eco_name%", value = "Steve")
        assertEquals(5.0, evaluator.evaluate("%eco_name% + 5", context))
    }

    @Test
    fun `division by zero returns null`() {
        stubPlaceholder(name = "%eco_x%", value = "0")
        assertNull(evaluator.evaluate("1 / %eco_x%", context))
    }

    @Test
    @DisplayName("expression with no placeholders evaluates directly")
    fun `expression no placeholders`() {
        assertEquals(9.0, evaluator.evaluate("3 * 3", context))
    }

    @Test
    @DisplayName("placeholder value used in complex expression")
    fun `placeholder value used complex`() {
        stubPlaceholder(name = "%eco_health%", value = "20")
        assertEquals(410.0, evaluator.evaluate("%eco_health% ^ 2 + 10", context))
    }

    @Test
    @DisplayName("invalid expression returns null")
    fun `invalid expression returns`() {
        assertNull(evaluator.evaluate("* 5", context))
    }

    @Test
    fun `formula value is evaluated`() {
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            firstArg<Collection<String>>().map { placeholder ->
                when (placeholder) {
                    "%amount%" -> "120-(120*(%eco_reduction%*0.01))"
                    "%eco_reduction%" -> "20"
                    else -> "0"
                }
            }
        }
        assertEquals(96.0, evaluator.evaluate("%amount%", context))
        assertEquals(-96.0, evaluator.evaluate("- %amount%", context))
        assertEquals(97.0, evaluator.evaluate("%amount% + 1", context))
    }

    @Test
    fun `self reference stops`() {
        stubPlaceholder(name = "%eco_loop%", value = "%eco_loop% + 1")
        assertEquals(8.0, evaluator.evaluate("%eco_loop%", context))
    }

    @Test
    fun `constant formula evaluates`() {
        stubPlaceholder(name = "%eco_angle%", value = "pi + pi")
        assertEquals(2 * PI, evaluator.evaluate("%eco_angle%", context))
    }

    @Test
    fun `single word value stays zero`() {
        stubPlaceholder(name = "%eco_flag%", value = "true")
        assertEquals(5.0, evaluator.evaluate("%eco_flag% + 5", context))
    }

    @Test
    fun `branching references stop`() {
        val names = (0 until 10).map { "%eco_branch_$it%" }
        val formula = names.joinToString(" + ")
        var resolutions = 0
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            resolutions++
            firstArg<Collection<String>>().map { formula }
        }
        assertTimeoutPreemptively(Duration.ofSeconds(5)) {
            evaluator.evaluate(formula, context)
        }
        assertTrue(resolutions <= 65, "resolved $resolutions times")
    }

}
