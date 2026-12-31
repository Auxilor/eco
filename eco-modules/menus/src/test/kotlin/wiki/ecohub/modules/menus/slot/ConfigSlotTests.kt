package wiki.ecohub.modules.menus.slot

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.slot
import io.mockk.unmockkObject
import io.mockk.verify
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config
import wiki.ecohub.core.Eco
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.ui.placeholder.PlaceholderContext

internal class ConfigSlotTests {
    private val provider = slot<SlotProvider>()
    private val menu = mockk<Menu>()
    private val eco = mockk<Eco>(relaxed = true)

    @BeforeEach
    fun mockEco() {
        mockkObject(Slot)
        every { Slot.builder(capture(provider)) } returns mockk(relaxed = true)
        every { eco.translatePlaceholders(any(), any()) } answers {
            firstArg<String>().replace(
                oldValue = "%player%",
                newValue = secondArg<PlaceholderContext>().player!!.name
            )
        }

        mockkObject(Eco)
        every { Eco.get() } returns eco
        mockkObject(Items)
    }

    @AfterEach
    fun unmockEco() {
        unmockkObject(Items)
        unmockkObject(Eco)
        unmockkObject(Slot)
    }

    private fun stubLookup(lookup: String): ItemStack {
        val item = mockk<ItemStack>()
        val testable = mockk<TestableItem>()
        every { testable.getItem() } returns item
        every { Items.lookup(lookup) } returns testable
        return item
    }

    private fun configWithItem(lookup: String): Config = mockk(relaxed = true) {
        every { getString("item") } returns lookup
        every { has("lore") } returns false
    }

    private fun playerNamed(playerName: String): Player {
        val player = mockk<Player>()
        every { player.name } returns playerName
        return player
    }

    @Test
    fun `head resolves per viewer`() {
        val aliceHead = stubLookup("player_head head:Alice")
        val bobHead = stubLookup("player_head head:Bob")

        ConfigSlot(configWithItem("player_head head:%player%"))

        assertSame(aliceHead, provider.captured.provide(playerNamed("Alice"), menu))
        assertSame(bobHead, provider.captured.provide(playerNamed("Bob"), menu))
    }

    @Test
    fun `resolved head is cached`() {
        val aliceHead = stubLookup("player_head head:Alice")

        ConfigSlot(configWithItem("player_head head:%player%"))

        assertSame(aliceHead, provider.captured.provide(playerNamed("Alice"), menu))
        assertSame(aliceHead, provider.captured.provide(playerNamed("Alice"), menu))
        verify(exactly = 1) { Items.lookup("player_head head:Alice") }
    }

    @Test
    fun `plain names are not italic`() {
        val copy = mockk<ItemStack>(relaxed = true)
        val shown = mockk<FastItemStack>(relaxed = true)
        val stone = stubLookup("stone")
        val config = configWithItem("stone")
        every { stone.clone() } returns copy
        every { eco.createFastItemStack(copy) } returns shown
        every { eco.formatMiniMessage(any()) } answers { firstArg() }
        every { config.has("name") } returns true
        every { config.getStringOrNull("name") } returns "Close"

        ConfigSlot(config)

        assertSame(copy, provider.captured.provide(playerNamed("Alice"), menu))
        verify(exactly = 1) { shown.setDisplayName(Component.text("Close")) }
    }

    @Test
    fun `plain item looked up once`() {
        val stone = stubLookup("stone")

        ConfigSlot(configWithItem("stone"))

        assertSame(stone, provider.captured.provide(playerNamed("Alice"), menu))
        assertSame(stone, provider.captured.provide(playerNamed("Bob"), menu))
        verify(exactly = 1) { Items.lookup("stone") }
    }
}
