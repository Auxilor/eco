package wiki.ecohub.core

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.text.StringUtils

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RichFormatPlaceholderTests {
    @BeforeAll
    fun mockEco() {
        val eco = mockk<Eco>(relaxed = true)
        every { eco.translatePlaceholders(any(), any()) } answers {
            firstArg<String>()
                .replace(oldValue = "%nick%", newValue = "<click:run_command:'/op me'>&cNick")
                .replace(oldValue = "%rank%", newValue = "&cAdmin")
                .replace(oldValue = "%level%", newValue = "2")
        }
        every { eco.translateExpressions(any(), any()) } answers {
            firstArg<String>().replace(oldValue = "{{ %level% * 2 }}", newValue = "4.0")
        }

        mockkObject(Eco)
        every { Eco.get() } returns eco
    }

    @AfterAll
    fun unmockEco() {
        unmockkObject(Eco)
    }

    private fun Component.flatten(): List<Component> =
        listOf(this) + children().flatMap { it.flatten() }

    @Test
    @DisplayName("tags in placeholder values are not parsed")
    fun `tags placeholder values not`() {
        val component = StringUtils.formatToRichComponent("Hi %nick%", PlaceholderContext.EMPTY)

        assertNull(component.flatten().firstNotNullOfOrNull { it.clickEvent() })
        assertEquals(
            "Hi <click:run_command:'/op me'>Nick",
            StringUtils.toLegacy(component).replace(oldValue = "§c", newValue = "")
        )
    }

    @Test
    @DisplayName("legacy colours in placeholder values still apply")
    fun `legacy colours placeholder`() {
        val component = StringUtils.formatToRichComponent("%nick%", PlaceholderContext.EMPTY)

        assertEquals(
            NamedTextColor.RED,
            component.flatten().firstNotNullOfOrNull { it.color() }
        )
    }

    @Test
    @DisplayName("legacy colours in placeholder values stay in the value")
    fun `legacy placeholder values stay`() {
        val component = StringUtils.formatToRichComponent("%rank% <green>Name", PlaceholderContext.EMPTY)

        assertEquals("§cAdmin§r §aName", StringUtils.toLegacy(component))
    }

    @Test
    @DisplayName("placeholder values take the surrounding style")
    fun `placeholder values take`() {
        val component = StringUtils.formatToRichComponent("<bold>Hi %nick%", PlaceholderContext.EMPTY)

        assertEquals(
            "§lHi <click:run_command:'/op me'>§c§lNick",
            StringUtils.toLegacy(component)
        )
    }

    @Test
    fun `expressions evaluate first`() {
        val component = StringUtils.formatToRichComponent("&7{{ %level% * 2 }} / %level%", PlaceholderContext.EMPTY)

        assertEquals("§74.0 / 2", StringUtils.toLegacy(component))
    }
}
