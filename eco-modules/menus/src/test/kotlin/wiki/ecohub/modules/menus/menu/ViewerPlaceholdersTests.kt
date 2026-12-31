package wiki.ecohub.modules.menus.menu

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.slot
import io.mockk.unmockkObject
import io.mockk.verify
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.HoverEvent
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.ui.placeholder.PlaceholderContext

internal class ViewerPlaceholdersTests {
    private val rank = Regex("%rank(_of the week)?%")
    private val eco = mockk<Eco>(relaxed = true)
    private val player = mockk<Player>(relaxed = true)
    private val copy = mockk<ItemStack>(relaxed = true)
    private val item = mockk<ItemStack>(relaxed = true)
    private val shared = mockk<FastItemStack>(relaxed = true)
    private val shown = mockk<FastItemStack>(relaxed = true)

    @BeforeEach
    fun setup() {
        mockkObject(Eco)
        every { Eco.get() } returns eco
        every { eco.formatMiniMessage(any()) } answers { firstArg() }
        every { eco.translatePlaceholders(any(), any()) } answers {
            val viewer = secondArg<PlaceholderContext>().player
            if (viewer === player) firstArg<String>().replace(rank, replacement = "1") else firstArg()
        }
        every { item.type } returns mockk<Material>(relaxed = true)
        every { item.clone() } returns copy
        every { eco.createFastItemStack(item) } returns shared
        every { eco.createFastItemStack(copy) } returns shown
        every { shown.unwrap() } returns copy
        every { shared.getDisplayNameComponent() } returns Component.text("Name")
    }

    @AfterEach
    fun teardown() {
        unmockkObject(Eco)
    }

    @Test
    fun `lore changes on a copy`() {
        val plain = Component.text("100% of 50%")
        val hover = HoverEvent.showText(Component.text("Hover"))
        every { shared.getLoreComponents() } returns listOf(plain, Component.text("Rank %rank%").hoverEvent(hover))

        val lore = slot<List<Component>>()
        every { shown.setLoreComponents(capture(lore)) } returns Unit

        assertSame(copy, item.withPlaceholdersFor(player))

        assertEquals(listOf("100% of 50%", "Rank 1"), lore.captured.map { plainText().serialize(it) })
        assertEquals(hover, lore.captured.last().hoverEvent())
        verify(exactly = 0) { shown.setDisplayName(any<Component>()) }
        verify(exactly = 0) { shared.setLoreComponents(any()) }
    }

    @Test
    fun `plain items stay the same`() {
        every { shared.getLoreComponents() } returns listOf(Component.text("Lore"), Component.text("%unknown%"))

        assertSame(item, item.withPlaceholdersFor(player))
    }

    @Test
    fun `parameters can have spaces`() {
        every { shared.getLoreComponents() } returns listOf(Component.text("100% of 50%, rank %rank_of the week%"))

        val lore = slot<List<Component>>()
        every { shown.setLoreComponents(capture(lore)) } returns Unit

        item.withPlaceholdersFor(player)

        assertEquals(listOf("100% of 50%, rank 1"), lore.captured.map { plainText().serialize(it) })
        assertEquals("Rank 1 (%page%)", "Rank %rank_of the week% (%page%)".withPlaceholdersFor(player))
    }

    @Test
    fun `titles take the viewer`() {
        assertEquals("Rank 1 (%page%)", "Rank %rank% (%page%)".withPlaceholdersFor(player))
    }
}
