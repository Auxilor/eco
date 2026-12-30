package wiki.ecohub.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.ui.text.StringUtils

class EmptyListStringTests {
    private val config = EcoConfigSection(
        ConfigType.YAML,
        mapOf(
            "empty" to emptyList<String>(),
            "list" to listOf("a", "b"),
            "text" to "value"
        )
    )

    private fun read(path: String) = config.getStringOrNull(path, false, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)

    @Test
    fun `empty list reads as empty`() {
        assertEquals("", read("empty"))
    }

    @Test
    fun `list and string unchanged`() {
        assertEquals("[a, b]", read("list"))
        assertEquals("value", read("text"))
    }

    @Test
    fun `missing key reads as null`() {
        assertNull(read("missing"))
    }
}
