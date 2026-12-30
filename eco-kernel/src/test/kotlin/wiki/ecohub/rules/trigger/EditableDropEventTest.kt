package wiki.ecohub.rules.trigger

import io.mockk.mockk
import org.bukkit.Location
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class EditableDropEventTest {
    // Distinct instances, as drops are tracked by identity rather than equality.
    private fun item(): ItemStack = mockk(relaxed = true)

    private fun eventWith(vararg drops: ItemStack) =
        EditableDropEvent(drops.toList(), DropCause.BLOCK, DropContext(), Location(null, 0.0, 0.0, 0.0))

    @Test
    fun `modifiers run once per drop`() {
        var runs = 0
        val event = eventWith(item())
        event.addModifier { drop ->
            runs++
            DropResult(drop, 1)
        }

        event.items
        val second = event.items

        assertEquals(1, runs)
        assertEquals(1, second.single().xp)
    }

    @Test
    fun `later modifiers still run`() {
        val event = eventWith(item())
        event.addModifier { drop -> DropResult(drop, 1) }
        event.items

        event.addModifier { drop -> DropResult(drop, 2) }

        assertEquals(3, event.items.single().xp)
    }

    @Test
    fun `modifier added mid-read runs`() {
        val event = eventWith(item())
        event.addModifier { drop ->
            event.addModifier { inner -> DropResult(inner, 2) }
            DropResult(drop, 1)
        }

        assertEquals(3, event.items.single().xp)
    }

    @Test
    fun `equal drops each modify`() {
        val event = eventWith(item(), item())
        var runs = 0
        event.addModifier { drop ->
            runs++
            DropResult(drop, 1)
        }

        event.items

        assertEquals(2, runs)
        assertEquals(listOf(1, 1), event.items.map { it.xp })
    }

    @Test
    fun `mid-read modifier hits all`() {
        val event = eventWith(item(), item())
        event.addModifier { drop ->
            if (event.drops.first() === drop) {
                event.addModifier { inner -> DropResult(inner, 2) }
            }
            DropResult(drop, 1)
        }

        assertEquals(listOf(3, 3), event.items.map { it.xp })
    }
}
