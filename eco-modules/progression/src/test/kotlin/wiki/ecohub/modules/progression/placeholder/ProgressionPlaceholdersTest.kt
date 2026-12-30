package wiki.ecohub.modules.progression.placeholder

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class ProgressionPlaceholdersTest {
    @Test
    fun injectsTheFixedNames() {
        assertEquals("5", ProgressionPlaceholders.inject(text = "%level%", type = "level", value = 5))
        assertEquals("V", ProgressionPlaceholders.inject(text = "%level_numeral%", type = "level", value = 5))
        assertEquals("4", ProgressionPlaceholders.inject(text = "%previous_level%", type = "level", value = 5))
        assertEquals("IV", ProgressionPlaceholders.inject(text = "%previous_level_numeral%", type = "level", value = 5))
    }

    @Test
    fun injectsOffsets() {
        assertEquals("7", ProgressionPlaceholders.inject(text = "%level_2%", type = "level", value = 5))
        assertEquals("3", ProgressionPlaceholders.inject(text = "%level_-2%", type = "level", value = 5))
        assertEquals("VII", ProgressionPlaceholders.inject(text = "%level_2_numeral%", type = "level", value = 5))
    }

    /**
     * Implementation notes:
     * - `assertEquals("7", ProgressionPlaceholders.inject(text = "%level_+2%", ...`: EcoPets' spawn-egg lore allowed `%level_+2%` while every other copy of this regex
     *   only allowed `%level_2%` and `%level_-2%`. The shared pattern is the superset, so
     *   migrating the egg path onto it cannot lose a form that already worked.
     */
    @Test
    fun anExplicitPlusIsAccepted() {
        assertEquals("7", ProgressionPlaceholders.inject(text = "%level_+2%", type = "level", value = 5))
        assertEquals("VII", ProgressionPlaceholders.inject(text = "%level_+2_numeral%", type = "level", value = 5))
        assertEquals("7", ProgressionPlaceholders.resolveOffset(args = "level_+2", type = "level", value = 5))
    }

    /**
     * Implementation notes:
     * - `assertNull(ProgressionPlaceholders.resolveOffset(args = "level_numeral...`: `%level_numeral%` must not be read as an offset of "numeral". The offset pattern
     *   requires digits, which is what keeps these two apart.
     */
    @Test
    @DisplayName("offset does not swallow the numeral name")
    fun `offset does not swallow`() {
        assertNull(ProgressionPlaceholders.resolveOffset(args = "level_numeral", type = "level", value = 5))
        assertEquals("V", ProgressionPlaceholders.inject(text = "%level_numeral%", type = "level", value = 5))
    }

    /**
     * Implementation notes:
     * - `assertEquals("%level%", ProgressionPlaceholders.inject(text = "%level%...`: A tier config must not resolve level placeholders, and vice versa.
     */
    @Test
    @DisplayName("type is respected so atier ladder never sees level")
    fun `type respected so atier ladder`() {
        assertEquals("3", ProgressionPlaceholders.inject(text = "%tier%", type = "tier", value = 3))
        assertEquals("5", ProgressionPlaceholders.inject(text = "%tier_2%", type = "tier", value = 3))

        assertEquals("%level%", ProgressionPlaceholders.inject(text = "%level%", type = "tier", value = 3))
        assertNull(ProgressionPlaceholders.resolveOffset(args = "tier_2", type = "level", value = 3))
    }

    /**
     * Implementation notes:
     * - `assertEquals("0", ProgressionPlaceholders.inject(text = "%previous_lev...`: Roman numerals have no zero and no negatives; an offset can walk below both, and a
     *   conversion that throws would do it from inside a tick.
     */
    @Test
    @DisplayName("non positive numerals fall back to digits")
    fun `non positive numerals fall`() {
        assertEquals("0", ProgressionPlaceholders.inject(text = "%previous_level_numeral%", type = "level", value = 1))
        assertEquals("-2", ProgressionPlaceholders.inject(text = "%level_-3_numeral%", type = "level", value = 1))
    }

    @Test
    @DisplayName("replaces every occurrence and leaves other text alone")
    fun `replaces occurrence leaves`() {
        assertEquals(
            "You reached 5 (V), up from 4. Next is 6.",
            ProgressionPlaceholders.inject(
                text = "You reached %level% (%level_numeral%), up from %previous_level%. Next is %level_1%.",
                type = "level",
                value = 5
            )
        )
    }

    @Test
    @DisplayName("unrelated placeholders are untouched")
    fun `unrelated placeholders`() {
        assertEquals(
            "%player% is 5 and %some_other% stays",
            ProgressionPlaceholders.inject(text = "%player% is %level% and %some_other% stays", type = "level", value = 5)
        )
    }

    /**
     * Implementation notes:
     * - `assertEquals("cost \$5", ProgressionPlaceholders.inject(text = "cost \...`: Guards the appendReplacement call: a $ or \ reaching it unquoted would throw.
     */
    @Test
    @DisplayName("a resolved value is never treated as aregex replacement")
    fun `resolved value never treated`() {
        assertEquals("cost \$5", ProgressionPlaceholders.inject(text = "cost \$%level%", type = "level", value = 5))
    }

    @Test
    @DisplayName("resolve offset returns null for anything else")
    fun `resolve offset returns null`() {
        assertNull(ProgressionPlaceholders.resolveOffset(args = "not_a_placeholder", type = "level", value = 5))
        assertNull(ProgressionPlaceholders.resolveOffset("level", "level", 5))
        assertNull(ProgressionPlaceholders.resolveOffset(args = "level_", type = "level", value = 5))
    }
}
