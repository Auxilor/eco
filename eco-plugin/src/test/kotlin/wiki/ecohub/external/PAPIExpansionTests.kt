package wiki.ecohub.external

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.plugin.PluginDescriptionFile
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.PlaceholderContext

internal class PAPIExpansionTests {
    private val plugin = mockk<EcoPlugin> {
        @Suppress("DEPRECATION")
        every { description } returns PluginDescriptionFile("EcoBits", "1", "Main")
    }

    private val expansion = mockk<PAPIExpansion>()

    @BeforeEach
    fun setUp() {
        val eco = mockk<Eco>()
        mockkObject(Eco)
        every { Eco.get() } returns eco
        every { eco.getPlaceholderValue(any(), any(), any()) } answers {
            val context = thirdArg<PlaceholderContext>()
            "${context.player != null} ${context.offlinePlayer != null}"
        }
        for (field in listOf("plugin" to plugin, "identifier" to "ecobits")) {
            PAPIExpansion::class.java.getDeclaredField(field.first).apply { isAccessible = true }.set(expansion, field.second)
        }
        every { expansion.onRequest(any(), any()) } answers { callOriginal() }
        every { expansion.onPlaceholderRequest(any(), any()) } answers { callOriginal() }
        every { expansion["resolve"](any<String>(), any<PlaceholderContext>()) } answers { callOriginal() }
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(Eco)
    }

    @Test
    fun `offline players are passed on`() {
        val player = mockk<OfflinePlayer> { every { isOnline } returns false }

        assertEquals("false true", expansion.onRequest(player, "coins"))
    }

    @Test
    fun `online players are passed on`() {
        val online = mockk<Player>(relaxed = true)
        every { online.isOnline } returns true
        every { online.player } returns online

        assertEquals("true true", expansion.onRequest(online, "coins"))
        verify { expansion.onPlaceholderRequest(online, "coins") }
    }

    @Test
    fun `no player is still allowed`() {
        assertEquals("false false", expansion.onRequest(null, "coins"))
    }
}
