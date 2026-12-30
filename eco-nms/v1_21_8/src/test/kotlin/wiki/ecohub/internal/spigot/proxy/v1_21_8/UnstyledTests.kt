package wiki.ecohub.internal.spigot.proxy.v1_21_8

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import wiki.ecohub.core.Eco
import wiki.ecohub.internal.spigot.proxy.common.item.unstyled

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UnstyledTests {
    private val red = Component.text("Eco").color(NamedTextColor.RED)

    @BeforeAll
    fun useVanillaFormat() {
        val eco = mockk<Eco>(relaxed = true)
        every { eco.getEcoPlugin().configYml.getBool("use-vanilla-item-name-format") } returns true
        mockkObject(Eco)
        every { Eco.get() } returns eco
    }

    @AfterAll
    fun cleanUp() {
        unmockkObject(Eco)
    }

    private fun marked(content: Component) = Component.text("\u00a7z").insertion("eco:display").append(content)

    @Test
    @DisplayName("plain display lines are left alone")
    fun `plain lines left alone`() {
        val line = marked(Component.text("Eco"))

        assertEquals(line, line.unstyled())
    }

    @Test
    @DisplayName("styled text in display lines is not italic")
    fun `styled lines not italic`() {
        assertEquals(marked(red.decoration(TextDecoration.ITALIC, false)), marked(red).unstyled())
    }
}
