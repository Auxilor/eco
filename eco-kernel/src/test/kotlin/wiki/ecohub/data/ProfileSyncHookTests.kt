package wiki.ecohub.data

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.core.scheduler.TaskContext
import wiki.ecohub.data.profile.EcoPlayerProfile
import wiki.ecohub.data.profile.ProfileHandler
import wiki.ecohub.data.profile.ProfileWriter
import wiki.ecohub.data.storage.PersistentDataHandler
import wiki.ecohub.data.storage.sql.SQLitePersistentDataHandler
import wiki.ecohub.data.storage.stubEcoConfigFactory
import wiki.ecohub.data.storage.unstubEcoConfigFactory
import java.util.UUID

/**
 * Cross-server sync drops a cached value when another server changes it, and leaves it alone while
 * this server has a newer one waiting to be saved. These are the two hooks it does that through.
 */
class ProfileSyncHookTests {
    companion object {
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            stubEcoConfigFactory()
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unstubEcoConfigFactory()
        }
    }

    private val sharedKey =
        PersistentDataKey(namespacedKeyOf(namespace = "synchook", key = "shared"), PersistentDataKeyType.INT, 0)
    private val localKey =
        PersistentDataKey(namespacedKeyOf(namespace = "synchook", key = "local"), PersistentDataKeyType.INT, 0, true)

    private val defaultHandler = mockk<PersistentDataHandler>(relaxed = true)
    private val localHandler = mockk<SQLitePersistentDataHandler>(relaxed = true)
    private val handler = mockk<ProfileHandler>(relaxed = true)

    init {
        every { handler.defaultHandler } returns defaultHandler
        every { handler.localHandler } returns localHandler
        every { handler.liveMigration } returns null
        every { handler.profileWriter.pendingValue(any(), any<PersistentDataKey<Int>>()) } returns null
    }

    @Test
    @DisplayName("an invalidated key is read again from the handler")
    fun `invalidated key read again`() {
        val uuid = UUID.randomUUID()
        every { defaultHandler.read(uuid, sharedKey) } returnsMany listOf(1, 2)
        val profile = EcoPlayerProfile(uuid, handler)

        assertEquals(1, profile.read(sharedKey))
        assertEquals(1, profile.read(sharedKey))

        profile.invalidate(sharedKey)

        assertEquals(2, profile.read(sharedKey))
    }

    @Test
    fun `invalidate keeps pending value`() {
        val uuid = UUID.randomUUID()
        every { defaultHandler.read(uuid, sharedKey) } returnsMany listOf(1, 2)
        every { handler.profileWriter.isPending(uuid, sharedKey) } returns true
        val profile = EcoPlayerProfile(uuid, handler)

        profile.write(sharedKey, 7)
        profile.invalidate(sharedKey)

        assertEquals(7, profile.read(sharedKey))
    }

    @Test
    fun `invalidate keeps unsaved value`() {
        val uuid = UUID.randomUUID()
        every { defaultHandler.read(uuid, sharedKey) } returns 1
        every { defaultHandler.hasWritesInFlight(uuid, sharedKey) } returns true
        val profile = EcoPlayerProfile(uuid, handler)

        profile.write(sharedKey, 7)
        profile.invalidate(sharedKey)
        profile.invalidateShared()

        assertEquals(7, profile.read(sharedKey))
    }

    @Test
    fun `racing invalidate refetches`() {
        val uuid = UUID.randomUUID()
        val profile = EcoPlayerProfile(uuid, handler)
        var reads = 0
        every { defaultHandler.read(uuid, sharedKey) } answers {
            reads++
            if (reads == 1) {
                profile.invalidate(sharedKey)
            }
            reads
        }

        assertEquals(2, profile.read(sharedKey))
    }

    @Test
    fun `racing write is kept`() {
        val uuid = UUID.randomUUID()
        val profile = EcoPlayerProfile(uuid, handler)
        every { handler.profileWriter.isPending(uuid, sharedKey) } returns true
        every { defaultHandler.read(uuid, sharedKey) } answers {
            profile.invalidate(sharedKey)
            profile.write(sharedKey, 1)
            1
        }

        assertEquals(1, profile.read(sharedKey))
        verify(exactly = 1) { defaultHandler.read(uuid, sharedKey) }
    }

    @Test
    fun `invalidateShared keeps pending`() {
        val uuid = UUID.randomUUID()
        every { defaultHandler.read(uuid, sharedKey) } returnsMany listOf(1, 2)
        every { handler.profileWriter.isPending(uuid, sharedKey) } returns true
        val profile = EcoPlayerProfile(uuid, handler)

        profile.write(sharedKey, 7)
        profile.invalidateShared()

        assertEquals(7, profile.read(sharedKey))
    }

    @Test
    @DisplayName("invalidating shared keys keeps local keys cached")
    fun `invalidating shared keys keeps`() {
        val uuid = UUID.randomUUID()
        every { defaultHandler.read(uuid, sharedKey) } returnsMany listOf(1, 2)
        every { localHandler.read(uuid, localKey) } returnsMany listOf(10, 20)
        val profile = EcoPlayerProfile(uuid, handler)

        profile.read(sharedKey)
        profile.read(localKey)

        profile.invalidateShared()

        assertEquals(2, profile.read(sharedKey))
        assertEquals(10, profile.read(localKey))
    }

    @Test
    @DisplayName("a write is pending until the tick saves it")
    fun `write pending until tick saves`() {
        val uuid = UUID.randomUUID()
        val config = mockk<ConfigYml>(relaxed = true)
        val scheduler = mockk<Scheduler>()
        val global = mockk<TaskContext>()
        val plugin = mockk<EcoPlugin>()
        val task = slot<Runnable>()

        every { plugin.configYml } returns config
        every { plugin.scheduler } returns scheduler
        every { scheduler.global() } returns global
        every { config.getInt("save-interval") } returns 1
        every { global.runTimer(any(), any(), capture(task)) } returns mockk()

        val writer = ProfileWriter(plugin, handler)
        writer.startTickingSaves()

        assertFalse(writer.isPending(uuid, sharedKey))

        writer.write(uuid, sharedKey, 5)
        assertTrue(writer.isPending(uuid, sharedKey))

        task.captured.run()
        assertFalse(writer.isPending(uuid, sharedKey))
        verify { defaultHandler.write(uuid, sharedKey, 5) }
    }

    @Test
    fun `pending writes found by uuid`() {
        val uuid = UUID.randomUUID()
        val config = mockk<ConfigYml>(relaxed = true)
        val scheduler = mockk<Scheduler>()
        val global = mockk<TaskContext>()
        val plugin = mockk<EcoPlugin>()
        val task = slot<Runnable>()

        every { plugin.configYml } returns config
        every { plugin.scheduler } returns scheduler
        every { scheduler.global() } returns global
        every { config.getInt("save-interval") } returns 1
        every { global.runTimer(any(), any(), capture(task)) } returns mockk()

        val writer = ProfileWriter(plugin, handler)
        writer.startTickingSaves()

        assertFalse(writer.hasPending(uuid))

        writer.write(uuid, sharedKey, 5)
        assertTrue(writer.hasPending(uuid))
        assertFalse(writer.hasPending(UUID.randomUUID()))

        task.captured.run()
        assertFalse(writer.hasPending(uuid))
    }

    @Test
    @DisplayName("a registered key is found by its id")
    fun `registered key found by id`() {
        assertSame(sharedKey, KeyRegistry.getKey(sharedKey.key))
        assertNull(KeyRegistry.getKey(namespacedKeyOf(namespace = "synchook", key = "never_registered")))
    }
}
