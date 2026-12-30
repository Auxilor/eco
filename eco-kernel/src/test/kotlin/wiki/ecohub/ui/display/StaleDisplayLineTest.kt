package wiki.ecohub.ui.display

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.display.lore.DisplayLines
import wiki.ecohub.ui.display.lore.DisplayLoreBuilder
import wiki.ecohub.ui.display.lore.LoreNode

class StaleDisplayLineTest {
    /**
     * A line added by a display module.
     */
    private fun ecoLine(text: String): LoreNode =
        LoreNode.display(Component.text(text, NamedTextColor.GRAY))

    /**
     * A display line after something has round-tripped the lore through legacy strings, which
     * revert doesn't recognise, so it is left on the item as a foreign line.
     */
    private fun flattenedLine(text: String): LoreNode =
        LoreNode.foreign(
            Component.empty()
                .append(Component.text(Display.PREFIX))
                .append(Component.text(text, NamedTextColor.GRAY))
        )

    private fun withoutStaleLines(vararg nodes: LoreNode): List<LoreNode> {
        val lore = DisplayLoreBuilder(nodes.toMutableList())
        lore.removeStaleLines()
        return lore.getNodes()
    }

    @Test
    @DisplayName("nothing is removed when no line is written twice")
    fun `nothing removed no line`() {
        val foreign = LoreNode.foreign(Component.text("Foreign lore"))
        val eco = ecoLine("Display line")

        Assertions.assertEquals(listOf(foreign, eco), withoutStaleLines(foreign, eco))
    }

    @Test
    @DisplayName("stale line left behind by revert is removed")
    fun `stale line left behind by`() {
        val eco = ecoLine("Display line")

        Assertions.assertEquals(listOf(eco), withoutStaleLines(flattenedLine("Display line"), eco))
    }

    @Test
    @DisplayName("every stale line of amulti line item is removed")
    fun `stale line amulti line item`() {
        val separator = ecoLine("----------------")
        val talent = ecoLine("Talent")

        Assertions.assertEquals(
            listOf(separator, talent),
            withoutStaleLines(flattenedLine("----------------"), flattenedLine("Talent"), separator, talent)
        )
    }

    @Test
    @DisplayName("foreign lore is kept when astale line is removed")
    fun `foreign lore kept astale line`() {
        val foreign = LoreNode.foreign(Component.text("Enchantment description"))
        val eco = ecoLine("Display line")

        Assertions.assertEquals(
            listOf(foreign, eco),
            withoutStaleLines(foreign, flattenedLine("Display line"), eco)
        )
    }

    @Test
    @DisplayName("only as many copies are removed as were written again")
    fun `only as many copies removed as`() {
        val kept = flattenedLine("Line")
        val eco = ecoLine("Line")

        Assertions.assertEquals(
            listOf(kept, eco),
            withoutStaleLines(flattenedLine("Line"), kept, eco)
        )
    }

    @Test
    fun testEmptyLoreIsLeftAlone() {
        val eco = ecoLine("Line")

        Assertions.assertEquals(emptyList<LoreNode>(), withoutStaleLines())
        Assertions.assertEquals(listOf(eco), withoutStaleLines(eco))
    }

    @Test
    @DisplayName("advanced enchantments line is kept")
    fun `advanced enchantments line`() {
        val advancedEnchantments = flattenedLine("Chance to harvest in 3x3 area.")
        val eco = ecoLine("Display line")

        Assertions.assertEquals(listOf(advancedEnchantments, eco), withoutStaleLines(advancedEnchantments, eco))
    }

    @Test
    @DisplayName("advanced enchantments line is not adisplay line")
    fun `advanced enchantments line not`() {
        Assertions.assertFalse(DisplayLines.isDisplayLine(flattenedLine("Chance to harvest in 3x3 area.").component))
    }

    @Test
    @DisplayName("repeated foreign line without prefix is kept")
    fun `repeated foreign line without`() {
        val foreign = LoreNode.foreign(Component.text("Line", NamedTextColor.GRAY))
        val eco = ecoLine("Line")

        Assertions.assertEquals(listOf(foreign, eco), withoutStaleLines(foreign, eco))
    }
}
