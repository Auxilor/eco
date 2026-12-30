package wiki.ecohub.modules.menus.helper

import io.mockk.every
import io.mockk.mockk
import org.bukkit.Material
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * A shift-click fills partial stacks of the same item before the first empty slot, so those are
 * the slots a menu has to check, not just the first empty one.
 */
class ShiftClickDestinationTests {
    private val stone = mockk<Material> { every { isAir } returns false }
    private val diamond = mockk<Material> { every { isAir } returns false }

    private val moved = stackOf(diamond, 10)

    @Test
    fun `partial stacks come first`() {
        val inventory = inventoryOf(stackOf(stone, 1), null, stackOf(diamond, 60))

        assertEquals(listOf(2, 1), inventory.shiftClickDestinations(moved))
    }

    @Test
    fun `a partial stack can take all`() {
        val inventory = inventoryOf(null, stackOf(diamond, 30))

        assertEquals(listOf(1), inventory.shiftClickDestinations(moved))
    }

    @Test
    fun `a full menu has no destination`() {
        val inventory = inventoryOf(stackOf(stone, 1), stackOf(diamond, 64))

        assertEquals(emptyList<Int>(), inventory.shiftClickDestinations(moved))
    }

    @Test
    fun `the menu stack limit applies`() {
        val inventory = inventoryOf(stackOf(diamond, 30), null, maxStackSize = 32)

        assertEquals(listOf(0, 1), inventory.shiftClickDestinations(moved))
    }

    @Test
    fun `overflow fills more empties`() {
        val inventory = inventoryOf(null, null, null, maxStackSize = 4)

        assertEquals(listOf(0, 1, 2), inventory.shiftClickDestinations(moved))
    }

    private fun inventoryOf(vararg contents: ItemStack?, maxStackSize: Int = 64): Inventory {
        val inventory = mockk<Inventory>()
        every { inventory.contents } returns arrayOf(*contents)
        every { inventory.maxStackSize } returns maxStackSize
        return inventory
    }

    private fun stackOf(material: Material, amount: Int): ItemStack {
        val stack = mockk<ItemStack>()
        every { stack.type } returns material
        every { stack.amount } returns amount
        every { stack.maxStackSize } returns 64
        every { stack.isSimilar(any()) } answers { firstArg<ItemStack?>()?.type == material }
        return stack
    }
}
