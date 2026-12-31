package wiki.ecohub.ui.placeholder

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.ui.text.formatEco

internal class PlayerlessExpressionTests {
    private val parser = PlaceholderParser()
    private val eco = mockk<Eco>(relaxed = true)

    @BeforeEach
    fun mockEco() {
        mockkObject(Eco)
        every { Eco.get() } returns eco
        every { eco.evaluate(any(), any()) } returns 4.0
        every { eco.formatMiniMessage(any()) } answers { firstArg() }
        every { eco.translatePlaceholders(any(), any()) } answers {
            val player = secondArg<PlaceholderContext>().player
            if (player == null) firstArg() else firstArg<String>().replace(oldValue = "%rank%", newValue = "1")
        }
    }

    @AfterEach
    fun unmockEco() {
        unmockkObject(Eco)
    }

    @Test
    fun `unknown value is kept`() {
        for (text in listOf("{{ %rank% * 2 }}", "{^{ %rank% * 2 }}", "{#{ %rank% * 2 }}")) {
            assertEquals(text, parser.translateExpressions(text, PlaceholderContext.EMPTY))
        }
    }

    @Test
    fun `plain maths is evaluated`() {
        assertEquals("4.0", parser.translateExpressions("{{ 2 * 2 }}", PlaceholderContext.EMPTY))
    }

    @Test
    fun `a player evaluates everything`() {
        val context = placeholderContext(player = mockk<Player>(relaxed = true))

        assertEquals("4.0", parser.translateExpressions("{{ %rank% * 2 }}", context))
    }

    @Test
    fun `player turns placeholders on`() {
        val player = mockk<Player>(relaxed = true)

        assertEquals("#1", "#%rank%".formatEco(player))
        assertEquals(listOf("#1"), listOf("#%rank%").formatEco(player))
        assertEquals("#%rank%", "#%rank%".formatEco())
        assertEquals("#%rank%", "#%rank%".formatEco(player, formatPlaceholders = false))
    }
}
