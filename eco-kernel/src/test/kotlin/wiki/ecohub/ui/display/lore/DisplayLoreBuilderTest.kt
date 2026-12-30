package wiki.ecohub.ui.display.lore

import net.kyori.adventure.text.Component
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.text.StringUtils

class DisplayLoreBuilderTest {
    private fun legacy(lore: List<Component>): List<String> = lore.map { StringUtils.toLegacy(it) }

    @Test
    @DisplayName("prepend and append keep module order")
    fun `prepend append keep module`() {
        val lore = DisplayLoreBuilder.ofForeign(listOf<Component>(Component.text("Foreign")))

        lore.prepend(listOf<Component>(Component.text("First prepend")))
        lore.append(listOf<Component>(Component.text("Append")))
        lore.prepend(listOf<Component>(Component.text("Second prepend")))

        Assertions.assertEquals(
            listOf("Second prepend", "First prepend", "Foreign", "Append"),
            legacy(lore.getNodes().map { it.component })
        )
        Assertions.assertArrayEquals(intArrayOf(0, 1, 3), lore.getDisplayIndices())
    }

    @Test
    @DisplayName("foreign lines are the same objects")
    fun `foreign lines same objects`() {
        val foreign: Component = Component.text("Foreign")
        val lore = DisplayLoreBuilder.ofForeign(listOf(foreign))

        lore.prepend(listOf<Component>(Component.text("Eco")))

        Assertions.assertSame(foreign, lore.getForeignLines()[0])
        Assertions.assertSame(foreign, lore.render(true)[1])
    }

    @Test
    fun `unread lore stays unread`() {
        var reads = 0
        val lore = DisplayLoreBuilder.ofForeign {
            reads++
            listOf(Component.text("Foreign"))
        }

        lore.append(emptyList())
        lore.prepend(emptyList())
        lore.removeStaleLines()

        Assertions.assertArrayEquals(intArrayOf(), lore.getDisplayIndices())
        Assertions.assertTrue(lore.isSynced())
        Assertions.assertEquals(0, reads)
    }

    @Test
    fun `lore is read once`() {
        var reads = 0
        val foreign: Component = Component.text("Foreign")
        val lore = DisplayLoreBuilder.ofForeign {
            reads++
            listOf(foreign)
        }

        lore.append(listOf<Component>(Component.text("After")))
        lore.prepend(listOf<Component>(Component.text("Before")))
        lore.removeStaleLines()

        Assertions.assertSame(foreign, lore.getForeignLines()[0])
        Assertions.assertEquals(listOf("Before", "Foreign", "After"), legacy(lore.render(false)))
        Assertions.assertArrayEquals(intArrayOf(0, 2), lore.getDisplayIndices())
        Assertions.assertFalse(lore.isSynced())
        Assertions.assertEquals(1, reads)
    }

    @Test
    @DisplayName("stale lines are still removed from lore read late")
    fun `stale lines removed late`() {
        val lore = DisplayLoreBuilder.ofForeign { listOf(Component.text(Display.PREFIX + "Eco")) }

        lore.append(listOf<Component>(Component.text("Eco")))
        lore.removeStaleLines()

        Assertions.assertArrayEquals(intArrayOf(0), lore.getDisplayIndices())
        Assertions.assertEquals(1, lore.getNodes().size)
    }

    @Test
    fun testRenderMarksDisplayLines() {
        val lore = DisplayLoreBuilder.ofForeign(emptyList())

        lore.append(listOf<Component>(Component.text("Eco")))

        Assertions.assertEquals(listOf(Display.PREFIX + "Eco"), legacy(lore.render(true)))
        Assertions.assertEquals(listOf("Eco"), legacy(lore.render(false)))
        Assertions.assertTrue(DisplayLines.isDisplayLine(lore.render(false)[0]))
    }
}
