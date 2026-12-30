package wiki.ecohub.ui.display.lore

import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.text.StringUtils

class LegacyLoreMatcherTest {
    private fun legacyRoundTrip(line: Component): Component = StringUtils.toComponent(StringUtils.toLegacy(line))

    @Test
    @DisplayName("foreign line keeps its component through alegacy module")
    fun `foreign line keeps component`() {
        val fancy = LoreNode.foreign(Component.text("Fancy", NamedTextColor.GOLD).font(Key.key("custom", "icons")))
        val rendered = listOf(fancy.component)

        val result = LegacyLoreMatcher.match(
            input = listOf(fancy),
            renderedInput = rendered,
            output = listOf(legacyRoundTrip(fancy.component), StringUtils.toComponent(Display.PREFIX + "§7New"))
        )

        Assertions.assertSame(fancy, result[0])
        Assertions.assertTrue(result[1].display)
        Assertions.assertEquals("§7New", StringUtils.toLegacy(result[1].component))
    }

    @Test
    @DisplayName("prepended lines become display nodes and existing nodes are kept")
    fun `prepended lines become display`() {
        val existing = LoreNode.display(Component.text("Existing", NamedTextColor.GRAY))
        val rendered = listOf(DisplayLines.mark(existing.component, true))

        val result = LegacyLoreMatcher.match(
            input = listOf(existing),
            renderedInput = rendered,
            output = listOf(StringUtils.toComponent(Display.PREFIX + "§aPrepended"), legacyRoundTrip(rendered[0]))
        )

        Assertions.assertTrue(result[0].display)
        Assertions.assertSame(existing, result[1])
    }

    @Test
    @DisplayName("foreign line with the prefix stays foreign")
    fun `foreign line prefix stays`() {
        val advancedEnchantments = LoreNode.foreign(
            Component.empty()
                .append(Component.text(Display.PREFIX))
                .append(Component.text("Enchant description", NamedTextColor.GRAY))
        )
        val rendered = listOf(advancedEnchantments.component)

        val result = LegacyLoreMatcher.match(
            input = listOf(advancedEnchantments),
            renderedInput = rendered,
            output = listOf(legacyRoundTrip(rendered[0]))
        )

        Assertions.assertSame(advancedEnchantments, result[0])
        Assertions.assertFalse(result[0].display)
    }

    @Test
    @DisplayName("rewritten foreign line is kept in its new form")
    fun `rewritten foreign line kept`() {
        val foreign = LoreNode.foreign(Component.text("Old"))
        val rewritten: Component = Component.text("New")

        val result = LegacyLoreMatcher.match(input = listOf(foreign), renderedInput = listOf(foreign.component), output = listOf(rewritten))

        Assertions.assertEquals(listOf(LoreNode.foreign(rewritten)), result)
    }

    @Test
    fun testRemovedLinesAreDropped() {
        val kept = LoreNode.foreign(Component.text("Kept"))
        val removed = LoreNode.foreign(Component.text("Removed"))

        val result = LegacyLoreMatcher.match(
            input = listOf(kept, removed),
            renderedInput = listOf(kept.component, removed.component),
            output = listOf(legacyRoundTrip(kept.component))
        )

        Assertions.assertEquals(listOf(kept), result)
    }
}
