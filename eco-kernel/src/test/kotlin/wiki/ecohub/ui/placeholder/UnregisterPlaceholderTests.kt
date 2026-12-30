package wiki.ecohub.ui.placeholder

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

internal class UnregisterPlaceholderTests {
    companion object {
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            val configYml = mockk<ConfigYml>()
            every { configYml.getInt("literal-cache-ttl") } returns 10

            val ecoPlugin = mockk<EcoPlugin>()
            every { ecoPlugin.configYml } returns configYml

            val eco = mockk<Eco>()
            every { eco.getEcoPlugin() } returns ecoPlugin

            mockkObject(Eco)
            every { Eco.get() } returns eco
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unmockkObject(Eco)
        }
    }

    private val plugin = mockk<EcoPlugin>()

    @Test
    fun `unregister removes placeholder`() {
        val placeholder = PlayerlessPlaceholder(plugin, "unregister_removed") { "value" }.register()

        placeholder.unregister()

        assertNull(PlaceholderManager.getRegisteredPlaceholder(plugin, "unregister_removed"))
        assert(PlaceholderManager.getRegisteredPlaceholders(plugin).none { it === placeholder })
    }

    @Test
    fun `unregister keeps replacement`() {
        val old = PlayerlessPlaceholder(plugin, "unregister_replaced") { "old" }.register()
        val replacement = PlayerlessPlaceholder(plugin, "unregister_replaced") { "new" }.register()

        old.unregister()

        assertSame(replacement, PlaceholderManager.getRegisteredPlaceholder(plugin, "unregister_replaced"))
    }
}
