package wiki.ecohub.modules.menus.helper

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.SlotBuilder
import wiki.ecohub.modules.menus.slot.SlotHandler
import wiki.ecohub.modules.menus.slot.SlotUpdater
import wiki.ecohub.modules.menus.slot.captive.CaptiveFilter
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Predicate

internal class GUIHelpersTests {
    private val player = mockk<Player>()
    private val menu = mockk<Menu>()
    private val menuSlot = mockk<Slot>()
    private val event = mockk<InventoryClickEvent>()
    private val builder = mockk<SlotBuilder>()
    private val handler = slot<SlotHandler>()
    private val clicks = CopyOnWriteArrayList<Any>()

    @BeforeEach
    fun setup() {
        every { event.whoClicked } returns player
    }

    private fun click(add: SlotBuilder.() -> SlotBuilder) {
        assertSame(builder, builder.add())
        handler.captured.handle(event, menuSlot, menu)
    }

    private val plain = { clicked: InventoryClickEvent, _: Slot, _: Menu -> clicks += clicked }
    private val withPlayer = { clicker: Player, _: InventoryClickEvent, _: Slot, _: Menu -> clicks += clicker }

    @Test
    fun `click handlers get the event`() {
        every { builder.onLeftClick(capture(handler)) } returns builder
        every { builder.onRightClick(capture(handler)) } returns builder
        every { builder.onShiftLeftClick(capture(handler)) } returns builder
        every { builder.onShiftRightClick(capture(handler)) } returns builder
        every { builder.onMiddleClick(capture(handler)) } returns builder
        every { builder.onClick(ClickType.DROP, capture(handler)) } returns builder

        click { onLeftClick(plain) }
        click { onRightClick(plain) }
        click { onShiftLeftClick(plain) }
        click { onShiftRightClick(plain) }
        click { onMiddleClick(plain) }
        click { onClick(ClickType.DROP, plain) }
        assertEquals(List(6) { event }, clicks)
    }

    @Test
    fun `click handlers get the player`() {
        every { builder.onLeftClick(capture(handler)) } returns builder
        every { builder.onRightClick(capture(handler)) } returns builder
        every { builder.onShiftLeftClick(capture(handler)) } returns builder
        every { builder.onShiftRightClick(capture(handler)) } returns builder
        every { builder.onMiddleClick(capture(handler)) } returns builder
        every { builder.onClick(ClickType.DROP, capture(handler)) } returns builder

        click { onLeftClick(withPlayer) }
        click { onRightClick(withPlayer) }
        click { onShiftLeftClick(withPlayer) }
        click { onShiftRightClick(withPlayer) }
        click { onMiddleClick(withPlayer) }
        click { onClick(ClickType.DROP, withPlayer) }
        assertEquals(List(6) { player }, clicks)
    }

    @Test
    fun `slots take filters`() {
        val item = mockk<ItemStack>()
        val predicate = slot<Predicate<Player>>()
        val filter = slot<CaptiveFilter>()
        val updater = slot<SlotUpdater>()
        every { builder.notCaptiveFor(capture(predicate)) } returns builder
        every { builder.setCaptiveFilter(capture(filter)) } returns builder
        every { builder.setUpdater(capture(updater)) } returns builder

        val noCaptive: (Player) -> Boolean = { it == player }
        val captives: (Player, Menu, ItemStack?) -> Boolean = { _, _, captive -> captive == item }
        val update: (Player, Menu, ItemStack) -> ItemStack = { _, _, previous -> previous }
        builder.notCaptiveFor(noCaptive)
        builder.setCaptiveFilter(captives)
        builder.setUpdater(update)

        assertTrue(predicate.captured.test(player))
        assertTrue(filter.captured.isAllowed(player, menu, item))
        assertSame(item, updater.captured.update(player, menu, item))
    }
}
