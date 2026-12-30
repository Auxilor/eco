package wiki.ecohub.rules.filter

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.text.hasEnumName

class EnumNamesTest {
    private val names = EnumNames(listOf("stone", "Diorite"))

    @Test
    fun `matches a lowercase key path`() {
        assertTrue(names.hasEnumName("stone"))
        assertTrue(names.hasEnumName("diorite"))
    }

    @Test
    fun `matches an enum constant name`() {
        assertTrue(names.hasEnumName("STONE"))
        assertTrue(names.hasEnumName("DIORITE"))
    }

    @Test
    fun `does not match a missing name`() {
        assertFalse(names.hasEnumName("granite"))
    }
}
