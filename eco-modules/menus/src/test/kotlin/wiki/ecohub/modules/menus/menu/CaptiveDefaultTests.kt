package wiki.ecohub.modules.menus.menu

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.menus.slot.Slot
import java.util.UUID

internal class CaptiveDefaultTests {
    private val player = mockk<Player>(relaxed = true)
    private val menu = mockk<EcoMenu>(relaxed = true)
    private val slot = mockk<Slot>(relaxed = true)
    private val inventory = mockk<Inventory>(relaxed = true)
    private val default = item()
    private val shown = item()
    private val rendered = RenderedInventory(menu, player)

    @BeforeEach
    fun setup() {
        mockkStatic(VIEWER_PLACEHOLDERS)
        every { default.withPlaceholdersFor(player) } returns shown
        every { player.uniqueId } returns UUID.randomUUID()
        every { menu.getRows() } returns 1
        every { menu.getColumns() } returns 1
        every { menu.getTitle() } returns "Title"
        every { menu.getSlot(any(), any(), any()) } returns slot
        every { slot.isCaptiveFromEmpty() } returns false
        every { slot.getItemStack(player) } returns default
        every { slot.isCaptive(player, menu) } returns false
        rendered.inventory = inventory
        forceRenderedInventory(player, rendered)

        rendered.render()
        every { inventory.getItem(0) } returns shown
        every { slot.isCaptive(player, menu) } returns true
    }

    @AfterEach
    fun teardown() {
        trackedForceRendered.remove(player.uniqueId)
        unmockkStatic(VIEWER_PLACEHOLDERS)
    }

    private fun item(): ItemStack = mockk(relaxed = true) {
        every { type } returns mockk<Material>(relaxed = true)
    }

    @Test
    fun `shown default is not captive`() {
        rendered.render()

        assertEquals(emptyMap<GUIPosition, ItemStack>(), rendered.captiveItems)
        verify(exactly = 0) { menu.callEvent(any(), any()) }
    }

    @Test
    fun `an opened slot is emptied`() {
        var content: ItemStack? = shown
        every { slot.isCaptiveFromEmpty() } returns true
        every { inventory.getItem(0) } answers { content }
        every { inventory.setItem(0, any()) } answers { content = secondArg() }

        rendered.render()

        assertNull(content)
        assertEquals(emptyMap<GUIPosition, ItemStack>(), rendered.captiveItems)
    }

    @Test
    fun `an equal item placed later counts`() {
        every { inventory.getItem(0) } returns null
        rendered.render()
        every { inventory.getItem(0) } returns shown

        rendered.render()

        assertEquals(mapOf(GUIPosition(row = 1, column = 1) to shown), rendered.captiveItems)
        verify(exactly = 1) { menu.callEvent(player, any()) }
    }

    @Test
    fun `a placed item is captive`() {
        val placed = item()
        every { inventory.getItem(0) } returns placed

        rendered.render()

        assertEquals(mapOf(GUIPosition(row = 1, column = 1) to placed), rendered.captiveItems)
        verify(exactly = 1) { menu.callEvent(player, any()) }
    }

    private companion object {
        private const val VIEWER_PLACEHOLDERS = "wiki.ecohub.modules.menus.menu.ViewerPlaceholdersKt"
    }
}
