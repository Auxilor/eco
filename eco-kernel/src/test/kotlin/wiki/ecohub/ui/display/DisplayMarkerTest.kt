package wiki.ecohub.ui.display

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.display.lore.DisplayLines
import wiki.ecohub.ui.text.StringUtils

class DisplayMarkerTest {
    private fun content(): Component = Component.text("Display line", NamedTextColor.GRAY)

    @Test
    @DisplayName("marked line with prefix is adisplay line")
    fun `marked line prefix adisplay`() {
        val line = DisplayLines.mark(content(), true)

        Assertions.assertTrue(DisplayLines.isDisplayLine(line))
        Assertions.assertEquals(Display.PREFIX + "§7Display line", StringUtils.toLegacy(line))
    }

    @Test
    @DisplayName("marked line without prefix is adisplay line")
    fun `marked line without prefix`() {
        val line = DisplayLines.mark(content(), false)

        Assertions.assertTrue(DisplayLines.isDisplayLine(line))
        Assertions.assertEquals("§7Display line", StringUtils.toLegacy(line))
    }

    @Test
    @DisplayName("marked line inside the italic wrapper is adisplay line")
    fun `marked line inside italic`() {
        val line = Component.empty()
            .decoration(TextDecoration.ITALIC, false)
            .append(DisplayLines.mark(content(), false))

        Assertions.assertTrue(DisplayLines.isDisplayLine(line))
    }

    @Test
    fun testMarkerIsNotOnTheWrapper() {
        val line = DisplayLines.mark(content(), true)

        Assertions.assertEquals(DisplayLines.MARKER, line.insertion())
        Assertions.assertNull(content().insertion())
    }

    @Test
    @DisplayName("prefix is removed from the owning shape")
    fun `prefix removed from owning`() {
        val line = Component.empty().append(
            Component.text(Display.PREFIX).append(content())
        )

        Assertions.assertEquals("§7Display line", StringUtils.toLegacy(DisplayLines.withoutPrefix(line)))
    }

    @Test
    @DisplayName("prefix is removed from the flat shape")
    fun `prefix removed from flat shape`() {
        val line = Component.empty()
            .append(Component.text(Display.PREFIX))
            .append(content())

        Assertions.assertFalse(DisplayLines.isDisplayLine(line))
        Assertions.assertEquals("§7Display line", StringUtils.toLegacy(DisplayLines.withoutPrefix(line)))
    }

    @Test
    @DisplayName("marker is removed from amarked line")
    fun `marker removed from amarked`() {
        val stripped = DisplayLines.withoutPrefix(DisplayLines.mark(content(), true))

        Assertions.assertEquals("§7Display line", StringUtils.toLegacy(stripped))
        Assertions.assertFalse(DisplayLines.isDisplayLine(stripped))
    }
}
