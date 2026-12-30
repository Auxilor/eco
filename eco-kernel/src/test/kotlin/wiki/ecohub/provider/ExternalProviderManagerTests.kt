package wiki.ecohub.provider

import io.mockk.every
import io.mockk.mockk
import org.bukkit.plugin.Plugin
import org.bukkit.plugin.PluginDescriptionFile
import org.bukkit.plugin.PluginLoadOrder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.BaseEcoPlugin

class ExternalProviderManagerTests {
    private var hookIsEnabled = false

    private var hookOrder = PluginLoadOrder.POSTWORLD

    private val hook = mockk<Plugin> {
        every { name } returns "Hook"
        every { isEnabled } answers { hookIsEnabled }
        every { description } answers { description(hookOrder, softDepends = emptyList()) }
    }

    private val plugin = mockk<BaseEcoPlugin>(relaxed = true) {
        every { name } returns "eco"
        every { isEnabled } returns true
        every { description } returns description(PluginLoadOrder.STARTUP, softDepends = listOf("Hook"))
        every { ecoServer.pluginManager.plugins } returns arrayOf(hook)
        every { isProviderDisabled(any()) } returns false
        every { getExternalProviderLoaders() } returns listOf(
            ExternalProviderLoader("Hook") { object : ExternalProvider {} }
        )
    }

    private val manager = ExternalProviderManager(plugin)

    @Test
    fun `later plugin is loaded`() {
        manager.load()

        assertEquals(listOf("Hook"), manager.getLoaded().values.toList())
    }

    @Test
    fun `failed plugin is skipped`() {
        hookOrder = PluginLoadOrder.STARTUP

        manager.load()

        assertEquals(0, manager.getLoaded().size)
    }

    @Test
    fun `disabled plugin is unloaded`() {
        manager.load()

        manager.unloadDisabled()

        assertEquals(0, manager.getLoaded().size)
    }

    @Test
    fun `enabled plugin stays loaded`() {
        manager.load()
        hookIsEnabled = true

        manager.unloadDisabled()

        assertEquals(1, manager.getLoaded().size)
    }

    private fun description(order: PluginLoadOrder, softDepends: List<String>) = mockk<PluginDescriptionFile> {
        every { load } returns order
        every { depend } returns emptyList()
        every { softDepend } returns softDepends
    }
}
