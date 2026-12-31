package wiki.ecohub.ui.placeholder

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.PlayerProfileResolver
import wiki.ecohub.ui.placeholder.type.OfflinePlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class OfflinePlaceholderTests {
    companion object {
        private val transientReads: MutableSet<UUID> = ConcurrentHashMap.newKeySet()
        private val sharedProfiles = ConcurrentHashMap<UUID, UUID>()
        private lateinit var onWrite: (UUID, PersistentDataKey<*>, Any) -> Unit

        @JvmStatic
        @BeforeAll
        fun stubEco() {
            val configYml = mockk<ConfigYml>()
            every { configYml.getInt("literal-cache-ttl") } returns 10

            val ecoPlugin = mockk<EcoPlugin>()
            every { ecoPlugin.configYml } returns configYml

            val eco = mockk<Eco>()
            every { eco.getEcoPlugin() } returns ecoPlugin
            every { eco.getPlayerProfileResolver() } returns PlayerProfileResolver {
                sharedProfiles[it.uniqueId] ?: it.uniqueId
            }
            every { eco.addProfileWriteListener(any()) } answers { onWrite = firstArg() }
            every { eco.runWithTransientProfile(any(), any()) } answers {
                transientReads += firstArg<UUID>()
                secondArg<Runnable>().run()
            }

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
    private val uuid = UUID.randomUUID()
    private val offline = mockk<OfflinePlayer> { every { uniqueId } returns uuid }
    private val online = mockk<Player> { every { uniqueId } returns uuid }

    private var balance = 5
    private val placeholder = OfflinePlayerPlaceholder(plugin, "coins") { "${it.uniqueId} $balance" }

    private fun value(context: PlaceholderContext) = placeholder.getValue("coins", context)

    @Test
    fun `offline players resolve`() {
        assertEquals("$uuid 5", value(PlaceholderContext.ofOffline(offline)))
        assertEquals(true, uuid in transientReads)
    }

    @Test
    fun `offline values are kept`() {
        value(PlaceholderContext.ofOffline(offline))
        balance = 6

        assertEquals("$uuid 5", value(PlaceholderContext.ofOffline(offline)))
    }

    @Test
    fun `writes drop kept values`() {
        value(PlaceholderContext.ofOffline(offline))
        balance = 6
        onWrite(uuid, mockk(), balance)

        assertEquals("$uuid 6", value(PlaceholderContext.ofOffline(offline)))
    }

    @Test
    fun `shared profiles stay separate`() {
        val profile = UUID.randomUUID()
        val other = mockk<OfflinePlayer> { every { uniqueId } returns UUID.randomUUID() }
        sharedProfiles[uuid] = profile
        sharedProfiles[other.uniqueId] = profile

        assertEquals("$uuid 5", value(PlaceholderContext.ofOffline(offline)))
        assertEquals("${other.uniqueId} 5", value(PlaceholderContext.ofOffline(other)))
        assertEquals(true, transientReads.containsAll(listOf(profile, uuid, other.uniqueId)))
    }

    @Test
    fun `own writes drop shared values`() {
        val profile = UUID.randomUUID()
        sharedProfiles[uuid] = profile
        value(PlaceholderContext.ofOffline(offline))
        balance = 6
        onWrite(uuid, mockk(), balance)

        assertEquals("$uuid 6", value(PlaceholderContext.ofOffline(offline)))

        balance = 7
        onWrite(profile, mockk(), balance)

        assertEquals("$uuid 7", value(PlaceholderContext.ofOffline(offline)))
    }

    @Test
    fun `online values are live`() {
        value(PlaceholderContext(online))
        balance = 6

        assertEquals("$uuid 6", value(PlaceholderContext(online)))
        assertEquals(false, uuid in transientReads)
    }

    @Test
    fun `no player gives no value`() {
        assertNull(value(PlaceholderContext.EMPTY))
    }

    @Test
    fun `online only ones stay empty`() {
        val onlineOnly = PlayerPlaceholder(plugin, "health") { "20" }

        assertNull(onlineOnly.getValue("health", PlaceholderContext.ofOffline(offline)))
    }

    @Test
    fun `copies keep the player`() {
        val context = PlaceholderContext.ofOffline(offline)

        assertEquals(offline, context.copyWithItem(null).offlinePlayer)
        assertEquals(offline, context.copy(item = null).offlinePlayer)
        assertEquals(online, context.copyWithPlayer(online).offlinePlayer)
        assertEquals(online, context.copy(player = online).offlinePlayer)
        assertNull(PlaceholderContext(online).copy(player = null).offlinePlayer)
    }
}
