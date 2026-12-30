package wiki.ecohub.modules.menus.helper

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config

internal class GUIRowsTests {
    private fun config(rows: Int?, pattern: List<String>, pages: List<Config> = emptyList()): Config {
        val config = mockk<Config>()
        every { config.getIntOrNull("gui.rows") } returns rows
        every { config.getStrings("gui.mask.pattern") } returns pattern
        every { config.getSubsections("gui.pages") } returns pages
        return config
    }

    private fun page(lines: Int): Config {
        val page = mockk<Config>()
        every { page.getStrings("mask.pattern") } returns List(lines) { "111111111" }
        return page
    }

    @Test
    fun `rows win when set`() {
        assertEquals(3, config(rows = 3, pattern = listOf("111111111", "111111111")).getGUIRows("gui"))
    }

    @Test
    fun `pattern lines give the rows`() {
        assertEquals(4, config(rows = null, pattern = List(4) { "111111111" }).getGUIRows("gui"))
    }

    @Test
    fun `default without any layout`() {
        assertEquals(6, config(rows = null, pattern = emptyList()).getGUIRows("gui"))
        assertEquals(2, config(rows = null, pattern = emptyList()).getGUIRows("gui", default = 2))
    }

    @Test
    fun `tallest page gives the rows`() {
        assertEquals(5, config(rows = null, pattern = emptyList(), pages = listOf(page(3), page(5))).getGUIRows("gui"))
    }
}
