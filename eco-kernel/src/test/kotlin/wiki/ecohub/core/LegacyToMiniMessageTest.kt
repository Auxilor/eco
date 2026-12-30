package wiki.ecohub.core

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.text.LegacyToMiniMessage

class LegacyToMiniMessageTest {
    @Test
    fun testColorCodes() {
        Assertions.assertEquals("<gray>Hello</gray>", LegacyToMiniMessage.convert("§7Hello"))
    }

    @Test
    fun testColorResetsDecorations() {
        Assertions.assertEquals(
            "<gray><bold>Bold</bold></gray><green>Plain</green>",
            LegacyToMiniMessage.convert("§7§lBold§aPlain")
        )
    }

    @Test
    fun testHexCodes() {
        Assertions.assertEquals(
            "<color:#ff8800>Orange</color>",
            LegacyToMiniMessage.convert("§x§f§f§8§8§0§0Orange")
        )
    }

    @Test
    fun testResetClosesEverything() {
        Assertions.assertEquals("<red><italic>A</italic></red>B", LegacyToMiniMessage.convert("§c§oA§rB"))
    }

    @Test
    @DisplayName("mini message tags are passed through")
    fun `mini message tags passed`() {
        Assertions.assertEquals(
            "<sprite:items:item/diamond> <gray>Gem</gray>",
            LegacyToMiniMessage.convert("<sprite:items:item/diamond> §7Gem")
        )
    }

    @Test
    @DisplayName("legacy color resets mini message tags")
    fun `legacy color resets mini`() {
        Assertions.assertEquals("<bold><reset><gray>Text</gray>", LegacyToMiniMessage.convert("<bold>§7Text"))
    }

    @Test
    @DisplayName("closing tag reset by legacy code is dropped")
    fun `closing tag reset by legacy`() {
        Assertions.assertEquals("<bold><reset><red>A</red>B", LegacyToMiniMessage.convert("<bold>§cA</bold>B"))
    }

    @Test
    @DisplayName("legacy color keeps font and hover tags")
    fun `legacy color keeps font hover`() {
        Assertions.assertEquals(
            "<font:uniform><hover:show_text:'Tip'><bold><reset><font:uniform><hover:show_text:'Tip'><gray>A</gray></hover>B</font>",
            LegacyToMiniMessage.convert("<font:uniform><hover:show_text:'Tip'><bold>§7A</hover>B</font>")
        )
    }

    @Test
    fun testLegacyResetKeepsFontTag() {
        Assertions.assertEquals(
            "<font:uniform><red><reset><font:uniform>A</font>",
            LegacyToMiniMessage.convert("<font:uniform><red>§rA</font>")
        )
    }

    @Test
    @DisplayName("mini message color closes legacy decorations")
    fun `mini message color closes`() {
        Assertions.assertEquals("<bold></bold><red>X", LegacyToMiniMessage.convert("§l<red>X"))
    }

    @Test
    @DisplayName("quoted arguments are converted on their own")
    fun `quoted arguments converted`() {
        Assertions.assertEquals(
            "<hover:show_text:'<red>Hi</red>'>Hover</hover>",
            LegacyToMiniMessage.convert("<hover:show_text:'§cHi'>Hover</hover>")
        )
    }

    @Test
    @DisplayName("nested tags stay inside hover text")
    fun `nested tags stay in hover`() {
        Assertions.assertEquals(
            "<hover:show_text:'<bold>Tip</bold> <green>Ready</green>'>Hover</hover>",
            LegacyToMiniMessage.convert("<hover:show_text:'<bold>Tip</bold> §aReady'>Hover</hover>")
        )
        Assertions.assertEquals(
            "<hover:show_text:\"2 > 1 <red>Hi</red>\">Hover</hover>",
            LegacyToMiniMessage.convert("<hover:show_text:\"2 > 1 §cHi\">Hover</hover>")
        )
        Assertions.assertEquals(
            "<hover:show_text:'It\\'s <bold>here</bold> <red>Hi</red>'>Hover</hover>",
            LegacyToMiniMessage.convert("<hover:show_text:'It\\'s <bold>here</bold> §cHi'>Hover</hover>")
        )
    }

    @Test
    @DisplayName("backslash before a newline in a quoted argument")
    fun `backslash before newline`() {
        Assertions.assertEquals(
            "<aqua><hover:show_text:'line\\\n<green>Tip</green>'>Hover</hover></aqua> after",
            LegacyToMiniMessage.convert("§b<hover:show_text:'line\\\n§aTip'>Hover</hover> after")
        )
    }

    @Test
    @DisplayName("apostrophe in an unquoted argument")
    fun `apostrophe unquoted`() {
        Assertions.assertEquals(
            "<green><click:suggest_command:don't>A</click></green>B",
            LegacyToMiniMessage.convert("§a<click:suggest_command:don't>A</click>B")
        )
    }

    @Test
    fun testUnknownCodesAreKept() {
        Assertions.assertEquals("§zText", LegacyToMiniMessage.convert("§zText"))
    }

    @Test
    fun testObjectTagsAreStripped() {
        Assertions.assertEquals(
            " Gem ",
            LegacyToMiniMessage.stripObjectTags("<sprite:items:item/diamond> Gem <head:Notch>")
        )
    }
}
