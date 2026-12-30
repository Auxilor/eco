package wiki.ecohub.rules.holder

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class HolderChangesTest {
    private data class Provided(val holder: String, val slot: String? = null)

    private fun answer(vararg entries: Pair<String, Provided>) = linkedMapOf(*entries)

    private fun classify(old: Map<String, Provided>, new: Map<String, Provided>) =
        KeyChanges<String, Provided>().apply { classify(old, new, holderOf = { it.holder }, slotOf = { it.slot }) }

    @Test
    fun newKeysAreAdded() {
        val changes = classify(old = answer(), new = answer("a" to Provided("sword")))

        assertEquals(listOf("a" to Provided("sword")), changes.added)
        assertEquals(emptyList<Pair<String, Provided>>(), changes.removed)
        assertEquals(emptySet<String>(), changes.moved)
    }

    @Test
    fun missingKeysAreRemoved() {
        val changes = classify(old = answer("a" to Provided("sword")), new = answer())

        assertEquals(emptyList<Pair<String, Provided>>(), changes.added)
        assertEquals(listOf("a" to Provided("sword")), changes.removed)
    }

    @Test
    fun slotChangeIsAMove() {
        val changes = classify(
            old = answer("a" to Provided(holder = "sword", slot = "mainhand")),
            new = answer("a" to Provided(holder = "sword", slot = "offhand"))
        )

        assertEquals(setOf("a"), changes.moved)
        assertTrue(changes.added.isEmpty() && changes.removed.isEmpty(), "A move neither adds nor removes")
    }

    @Test
    @DisplayName("holder swap under same key is remove then add")
    fun `holder swap under same key`() {
        val changes = classify(
            old = answer("a" to Provided(holder = "sword", slot = "mainhand")),
            new = answer("a" to Provided(holder = "axe", slot = "offhand"))
        )

        assertEquals(listOf("a" to Provided(holder = "sword", slot = "mainhand")), changes.removed)
        assertEquals(listOf("a" to Provided(holder = "axe", slot = "offhand")), changes.added)
        assertEquals(emptySet<String>(), changes.moved, "A swap is not also a move")
    }

    @Test
    fun unchangedKeysAreIgnored() {
        val same = answer("a" to Provided(holder = "sword", slot = "mainhand"))
        val changes = classify(old = same, new = LinkedHashMap(same))

        assertTrue(changes.added.isEmpty() && changes.removed.isEmpty() && changes.moved.isEmpty())
    }

    @Test
    @DisplayName("classifying several providers accumulates")
    fun `classifying several providers`() {
        val changes = KeyChanges<String, Provided>()
        changes.classify(old = answer(), new = answer("a" to Provided("sword")), holderOf = { it.holder }, slotOf = { it.slot })
        changes.classify(old = answer("b" to Provided("ring")), new = answer(), holderOf = { it.holder }, slotOf = { it.slot })

        assertEquals(listOf("a" to Provided("sword")), changes.added)
        assertEquals(listOf("b" to Provided("ring")), changes.removed)
    }

    @Test
    @DisplayName("same answer needs same keys values and order")
    fun `same answer needs same keys`() {
        val old = answer("a" to Provided("sword"), "b" to Provided("ring"))

        assertTrue(isSameAnswer(old, answer("a" to Provided("sword"), "b" to Provided("ring"))) { it.slot })
        assertFalse(isSameAnswer(old, answer("b" to Provided("ring"), "a" to Provided("sword"))) { it.slot }, "Order matters")
        assertFalse(isSameAnswer(old, answer("a" to Provided("sword"))) { it.slot }, "Size matters")
        assertFalse(isSameAnswer(old, answer("a" to Provided("axe"), "b" to Provided("ring"))) { it.slot })
    }

    @Test
    fun slotChangeIsADifferentAnswer() {
        val old = answer("a" to Provided(holder = "sword", slot = "mainhand"))

        assertFalse(isSameAnswer(old, answer("a" to Provided(holder = "sword", slot = "offhand"))) { it.slot })
    }
}
