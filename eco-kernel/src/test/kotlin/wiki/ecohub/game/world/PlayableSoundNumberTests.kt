package wiki.ecohub.game.world

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config
import wiki.ecohub.core.Eco
import wiki.ecohub.game.sound.AbstractPlayableSound
import wiki.ecohub.ui.placeholder.PlaceholderContext

internal class PlayableSoundNumberTests {
    private lateinit var config: Config

    @BeforeEach
    fun setup() {
        config = mockk()

        mockkObject(Eco)
        val eco = mockk<Eco>()
        every { Eco.get() } returns eco
        every { eco.evaluate("0.5 * 4", any()) } returns 2.0
        every { eco.evaluate("3 - 1", any()) } returns 2.0
        every { eco.evaluate("not a number", any()) } returns null
    }

    @AfterEach
    fun teardown() {
        unmockkObject(Eco)
    }

    @Test
    fun `plain number is read directly`() {
        every { config.getDoubleOrNull("pitch") } returns 1.5

        assertEquals(1.5, AbstractPlayableSound.readNumber(config, "pitch", 1.0, PlaceholderContext.EMPTY))
    }

    @Test
    fun `expression string is evaluated`() {
        every { config.getDoubleOrNull("pitch") } returns null
        every { config.getStringOrNull("pitch") } returns "0.5 * 4"

        assertEquals(2.0, AbstractPlayableSound.readNumber(config, "pitch", 1.0, PlaceholderContext.EMPTY))
    }

    @Test
    fun `missing path uses the fallback`() {
        every { config.getDoubleOrNull("pitch") } returns null
        every { config.getStringOrNull("pitch") } returns null

        assertEquals(1.0, AbstractPlayableSound.readNumber(config, "pitch", 1.0, PlaceholderContext.EMPTY))
    }

    @Test
    @DisplayName("unevaluable expression uses the fallback")
    fun `unevaluable expression uses`() {
        every { config.getDoubleOrNull("pitch") } returns null
        every { config.getStringOrNull("pitch") } returns "not a number"

        assertEquals(1.0, AbstractPlayableSound.readNumber(config, "pitch", 1.0, PlaceholderContext.EMPTY))
    }

    @Test
    @DisplayName("range part reads a plain number")
    fun `range part reads plain number`() {
        assertEquals(0.5, AbstractPlayableSound.readRangePart("0.5", 1.0, PlaceholderContext.EMPTY))
    }

    @Test
    @DisplayName("range part evaluates an expression")
    fun `range part evaluates`() {
        assertEquals(2.0, AbstractPlayableSound.readRangePart("3 - 1", 1.0, PlaceholderContext.EMPTY))
    }

    @Test
    @DisplayName("range part falls back when unevaluable")
    fun `range part falls back`() {
        assertEquals(1.0, AbstractPlayableSound.readRangePart("not a number", 1.0, PlaceholderContext.EMPTY))
    }
}
