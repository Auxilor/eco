package wiki.ecohub.ui.display.bossbar

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import net.kyori.adventure.bossbar.BossBar
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config
import wiki.ecohub.core.Eco
import java.util.logging.Logger

class BossBarStylesTest {
    private val logger = mockk<Logger>(relaxed = true)

    @BeforeEach
    fun setUp() {
        val eco = mockk<Eco>(relaxed = true)
        mockkObject(Eco)
        every { Eco.get() } returns eco
        every { eco.getEcoPlugin().logger } returns logger
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(Eco)
    }

    private fun config(value: String?): Config = mockk {
        every { has(any()) } returns (value != null)
        every { getString(any()) } returns value.orEmpty()
    }

    @Test
    fun `warns once for a bad color`() {
        val config = config("core_color")

        repeat(times = 2) {
            assertEquals(BossBar.Color.BLUE, config.getBossBarColor("bar.color", BossBar.Color.BLUE))
        }

        verify(exactly = 1) {
            logger.warning("Invalid boss bar color 'core_color' at bar.color, using BLUE")
        }
    }

    @Test
    fun `warns for a bad style`() {
        assertEquals(BossBar.Overlay.PROGRESS, config("core_style").getBossBarOverlay("bar.style"))

        verify(exactly = 1) {
            logger.warning("Invalid boss bar style 'core_style' at bar.style, using PROGRESS")
        }
    }

    @Test
    fun `is quiet when missing or valid`() {
        assertEquals(BossBar.Color.WHITE, config(null).getBossBarColor("bar.color"))
        assertEquals(BossBar.Overlay.PROGRESS, config("solid").getBossBarOverlay("bar.style"))

        verify(exactly = 0) { logger.warning(any<String>()) }
    }
}
