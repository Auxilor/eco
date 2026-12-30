package wiki.ecohub.modules.menus.component

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkObject
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config
import wiki.ecohub.core.Eco
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.menu.MenuLayer
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.SlotBuilder
import wiki.ecohub.modules.menus.slot.SlotProvider

internal class PositionedComponentTests {
    private val builder = mockk<MenuBuilder>(relaxed = true)

    private class StubComponent(
        override val locations: List<SlotLocation>,
        override val isEnabled: Boolean = true
    ) : PositionedComponent {
        override fun getSlotAt(row: Int, column: Int): Slot? = null
    }

    @AfterEach
    fun teardown() {
        unmockkAll()
    }

    private fun configButton(config: Config, enabledByDefault: Boolean, defaultItem: String? = "stone"): ConfigButton {
        mockkObject(Items)
        every { Items.lookup(any()) } returns mockk<TestableItem> {
            every { getItem() } returns mockk<ItemStack>(relaxed = true)
        }
        mockkConstructor(ItemStackBuilder::class)
        every { anyConstructed<ItemStackBuilder>().build() } returns mockk<ItemStack>()
        mockkObject(Eco)
        val eco = mockk<Eco>()
        every { Eco.get() } returns eco
        mockkObject(Slot)
        every { Slot.builder(any<SlotProvider>()) } returns mockk<SlotBuilder>(relaxed = true)

        return ConfigButton(config, defaultItem = defaultItem, enabledByDefault = enabledByDefault)
    }

    private fun enabledConfig(enabled: Boolean?) = mockk<Config>(relaxed = true) {
        every { getBoolOrNull("enabled") } returns enabled
        every { getStringOrNull(any()) } returns null
        every { getSubsectionOrNull(any()) } returns null
        every { has(any()) } returns false
        every { getSubsections("locations") } returns emptyList()
        every { getIntOrNull(any()) } returns 1
        every { getInt(any()) } returns 1
    }

    @Test
    fun `added at every location`() {
        val component = StubComponent(listOf(SlotLocation(row = 6, column = 1), SlotLocation(row = 6, column = 9)))

        builder.addComponent(component)

        verify(exactly = 1) { builder.addComponent(layer = MenuLayer.MIDDLE, row = 6, column = 1, component) }
        verify(exactly = 1) { builder.addComponent(layer = MenuLayer.MIDDLE, row = 6, column = 9, component) }
    }

    @Test
    fun `disabled component not added`() {
        builder.addComponent(StubComponent(listOf(SlotLocation(row = 6, column = 1)), isEnabled = false))

        verify(exactly = 0) { builder.addComponent(layer = any<Int>(), row = any(), column = any(), component = any()) }
    }

    @Test
    fun `explicit layer wins`() {
        val component = StubComponent(listOf(SlotLocation(row = 2, column = 3)))

        builder.addComponent(MenuLayer.LOWER, component)

        verify(exactly = 1) { builder.addComponent(layer = MenuLayer.LOWER, row = 2, column = 3, component) }
    }

    @Test
    fun `enabled flag overrides default`() {
        assertEquals(false, configButton(enabledConfig(false), enabledByDefault = true).isEnabled)
        assertEquals(true, configButton(enabledConfig(true), enabledByDefault = false).isEnabled)
        assertEquals(true, configButton(enabledConfig(null), enabledByDefault = true).isEnabled)
        assertEquals(false, configButton(enabledConfig(null), enabledByDefault = false).isEnabled)
    }

    @Test
    fun `missing item does not throw`() {
        configButton(enabledConfig(null), enabledByDefault = true, defaultItem = null)
    }

    private val air = mockk<Material> { every { isAir } returns true }

    private val airItem = mockk<ItemStack>(relaxed = true) { every { type } returns air }

    private fun airButton(config: Config, create: (Config) -> ConfigButton = { ConfigButton(it) }): SlotProvider {
        mockkObject(Items)
        every { Items.lookup(any()) } returns mockk<TestableItem> { every { getItem() } returns airItem }
        mockkConstructor(ItemStackBuilder::class)
        every { anyConstructed<ItemStackBuilder>().build() } returns mockk<ItemStack>()
        every { anyConstructed<ItemStackBuilder>().setDisplayName(any<String>()) } returns mockk<ItemStackBuilder>()
        mockkObject(Eco)
        val eco = mockk<Eco>()
        every { Eco.get() } returns eco
        val provider = slot<SlotProvider>()
        mockkObject(Slot)
        every { Slot.builder(capture(provider)) } returns mockk<SlotBuilder>(relaxed = true)

        create(config)

        return provider.captured
    }

    @Test
    fun `no name or lore keeps air item`() {
        val provider = airButton(enabledConfig(null))

        assertSame(airItem, provider.provide(mockk(), mockk()))
        verify(exactly = 0) { anyConstructed<ItemStackBuilder>().build() }
    }

    @Test
    fun `named air item uses builder`() {
        val config = enabledConfig(null)
        every { config.getStringOrNull("name") } returns "Name"

        airButton(config)

        verify(exactly = 1) { anyConstructed<ItemStackBuilder>().setDisplayName("Name") }
        verify(exactly = 1) { anyConstructed<ItemStackBuilder>().build() }
    }

    @Test
    fun `reads state keys and formats`() {
        val config = enabledConfig(null)
        every { config.getStringOrNull("item.active") } returns "%arrow%"
        every { config.getStringOrNull("item") } returns "stone"
        every { config.getStringOrNull("name.active") } returns "Active %page%"
        every { config.getStringOrNull("name") } returns "Name"

        airButton(config) { buttonConfig ->
            ConfigButton(buttonConfig, state = "active", format = { line ->
                line.replace(oldValue = "%arrow%", newValue = "arrow").replace(oldValue = "%page%", newValue = "1")
            })
        }

        verify(exactly = 1) { Items.lookup("arrow") }
        verify(exactly = 1) { anyConstructed<ItemStackBuilder>().setDisplayName("Active 1") }
    }
}
