package wiki.ecohub.ui.text

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.ui.placeholder.PlaceholderContext

internal class RichItemTextTests {
    @BeforeEach
    fun mockEco() {
        val eco = mockk<Eco>(relaxed = true)
        mockkObject(Eco)
        every { Eco.get() } returns eco
        every { eco.translateExpressions(any(), any()) } answers { firstArg() }
        every { eco.translatePlaceholders(any(), any()) } answers {
            firstArg<String>().replace(oldValue = "%level%", newValue = "2")
        }
    }

    @AfterEach
    fun unmockEco() {
        unmockkObject(Eco)
    }

    private fun rich(text: String): Component? = StringUtils.formatToRichComponentOrNull(text, PlaceholderContext.EMPTY)

    @Test
    fun `legacy text needs no component`() {
        for (text in listOf("&aName", "a < b", "<red><bold>Name", "<gradient:red:blue>Name</gradient> %level%")) {
            assertNull(rich(text), text)
        }
    }

    @Test
    fun `fonts and events are kept`() {
        assertEquals(Key.key("minecraft:uniform"), rich("<font:minecraft:uniform>Level %level%</font>")?.font())
        assertNotNull(rich("&7Some <hover:show_text:'Tip'>text</hover>"))
        assertNotNull(rich("<click:run_command:'/spawn'>text</click>"))
    }

    @Test
    fun `shadows are kept in any case`() {
        for (text in listOf("<shadow:#000000>Name", "<SHADOW:#000000>Name", "<!shadow>Name", "<red>A <!shadow>Name")) {
            assertNotNull(rich(text), text)
        }
    }

    @Test
    fun `unknown values stay whole`() {
        val text = "{{ %unknown% * 2 }} %unknown%"

        assertEquals(text, (rich("<font:uniform>$text</font>") as? TextComponent)?.content())
    }

    @Test
    fun `list lines keep their indent`() {
        val lines = listOf("Top", "  %list%", "End").expandLines("%list%" to { listOf("one", "two") })

        assertEquals(listOf("Top", "  one", "  two", "End"), lines)
    }

    @Test
    fun `unused lists are not made`() {
        assertEquals(listOf("Top"), listOf("Top").expandLines("%list%" to { error("not needed") }))
    }

    @Test
    fun `values replace in order`() {
        assertEquals("2 of 3", "%a% of %b%".replaceEach("%a%" to "2", "%b%" to "3"))
    }
}
