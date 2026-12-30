package wiki.ecohub.modules.menus.menu

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.menus.helper.dispenserMenu
import wiki.ecohub.modules.menus.helper.modify
import wiki.ecohub.modules.menus.page.Page
import java.util.function.Function

internal class MenuBuilderTests {
    private val player = mockk<Player>()

    @Test
    fun `dispenser menus are square`() {
        val built = mutableListOf<Menu>()
        val remember: (Menu) -> Unit = { built += it }
        val change: (MenuBuilder) -> Unit = { builder -> builder.onBuild(remember) }
        val menu = dispenserMenu { modify(change) }

        assertEquals(3, menu.getRows())
        assertEquals(3, menu.getColumns())
        assertEquals(listOf(menu), built)
    }

    @Test
    fun `the default page is opened`() {
        val menu = mockk<Menu>(relaxed = true)
        val handler = slot<OpenHandler>()
        val builder = mockk<MenuPagesBuilder>()
        val result = mockk<MenuBuilder>()
        every { builder.defaultPage(any<Int>()) } answers { callOriginal() }
        every { builder.defaultPage(any<Function<Player, Int>>()) } answers { callOriginal() }
        every { builder.onOpen(capture(handler)) } returns result

        assertSame(result, builder.defaultPage(2))
        handler.captured.handle(player, menu)

        verify { menu.setState(player, key = Page.PAGE_KEY, value = 2) }
    }

    @Test
    fun `merged menus share their state`() {
        val base = mockk<Menu>(relaxed = true) { every { getState(player) } returns mapOf("a" to 1) }
        val additional = mockk<Menu>(relaxed = true) { every { getState(player) } returns mapOf("b" to 2) }
        val merged = MergedStateMenu(base, additional)

        assertEquals(mapOf("a" to 1, "b" to 2), merged.getState(player))
        merged.setState(player, key = "a", value = 3)
        merged.removeState(player, "a")
        merged.clearState(player)

        verify { base.setState(player, key = "a", value = 3) }
        for (menu in listOf(base, additional)) {
            verify { menu.removeState(player, "a") }
            verify { menu.clearState(player) }
        }
    }

    @Test
    fun `slots convert to rows and back`() {
        assertEquals(2 to 3, MenuUtils.convertSlotToRowColumn(11))
        assertEquals(11, MenuUtils.rowColumnToSlot(row = 2, column = 3))
        assertTrue((0..53).all { slot ->
            val (row, column) = MenuUtils.convertSlotToRowColumn(slot)
            MenuUtils.rowColumnToSlot(row, column) == slot
        })
    }
}
