package wiki.ecohub.ui.display

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.display.lore.DisplayLines

class DisplayLineTest {
    @Test
    fun testPlainDisplayLine() {
        Assertions.assertTrue(
            DisplayLines.isDisplayLine(Component.text(Display.PREFIX + "§7Display line"))
        )
    }

    /**
     * Implementation notes:
     * - `val line = Component.empty()`: Lore lines are wrapped in an empty parent to force italics off.
     */
    @Test
    fun testWrappedDisplayLine() {
        val line = Component.empty()
            .decoration(TextDecoration.ITALIC, false)
            .append(Component.text(Display.PREFIX + "§7Display line"))

        Assertions.assertTrue(DisplayLines.isDisplayLine(line))
    }

    @Test
    @DisplayName("foreign lore line is not adisplay line")
    fun `foreign lore line not adisplay`() {
        Assertions.assertFalse(
            DisplayLines.isDisplayLine(Component.text("§7Enchantment description"))
        )

        Assertions.assertFalse(
            DisplayLines.isDisplayLine(
                Component.empty().append(Component.text("Enchantment description", NamedTextColor.GRAY))
            )
        )
    }

    /**
     * Implementation notes:
     * - `val line = Component.empty()`: The shape eco writes persisted display lore in: the prefix owns the coloured text
     *   after it, wrapped to force italics off.
     */
    @Test
    @DisplayName("eco item base lore is adisplay line")
    fun `eco item base lore adisplay`() {
        val line = Component.empty()
            .decoration(TextDecoration.ITALIC, false)
            .append(
                Component.text(Display.PREFIX)
                    .append(Component.text("This cobblestone is enchanted", NamedTextColor.GRAY))
            )

        Assertions.assertTrue(DisplayLines.isDisplayLine(line))
    }

    /**
     * Implementation notes:
     * - `val line = Component.empty()`: The shape Bukkit's ItemMeta#setLore(List) writes a legacy string in, which is how
     *   AdvancedEnchantments writes its enchantment descriptions: the prefix is a leaf
     *   sitting beside the rest of the line rather than owning it.
     */
    @Test
    @DisplayName("prefix beside the line is not adisplay line")
    fun `prefix beside line not`() {
        val line = Component.empty()
            .append(Component.text(Display.PREFIX))
            .append(Component.text("* ", NamedTextColor.YELLOW))
            .append(Component.text("Chance to harvest in 3x3 area.", NamedTextColor.DARK_GRAY))

        Assertions.assertFalse(DisplayLines.isDisplayLine(line))
    }

    @Test
    @DisplayName("non text line is not adisplay line")
    fun `non text line not adisplay`() {
        Assertions.assertFalse(DisplayLines.isDisplayLine(Component.translatable("item.eco.test")))
        Assertions.assertFalse(DisplayLines.isDisplayLine(Component.empty()))
    }
}
