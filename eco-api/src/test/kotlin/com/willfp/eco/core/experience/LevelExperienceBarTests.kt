package com.willfp.eco.core.experience

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.config.interfaces.Config
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class LevelExperienceBarTests {
    private val settings = ConcurrentHashMap<String, Any>(
        mapOf(
            "enabled" to true,
            "mode" to "temporary",
            "duration" to 2500,
            "skill" to "",
            "priority" to 50
        )
    )

    private val displays = mapOf(
        "a" to ExperienceBarDisplay(0.25f, 1),
        "b" to ExperienceBarDisplay(0.5f, 2)
    )

    private val logRecords = CopyOnWriteArrayList<LogRecord>()

    private val testLogger = Logger.getAnonymousLogger().apply {
        useParentHandlers = false
        addHandler(object : Handler() {
            override fun publish(record: LogRecord) {
                logRecords += record
            }

            override fun flush() = Unit

            override fun close() = Unit
        })
    }

    private val section = mockk<Config> {
        every { getBool(any()) } answers { setting(firstArg()) as Boolean }
        every { getString(any()) } answers { setting(firstArg()) as String }
        every { getInt(any()) } answers { setting(firstArg()) as Int }
    }

    private val plugin = mockk<EcoPlugin> {
        every { configYml } returns mockk {
            every { getSubsection("exp-bar") } returns section
        }
        every { logger } returns testLogger
    }

    private val player = mockk<Player> { every { uniqueId } returns UUID.randomUUID() }

    private val registered = mockk<ExperienceBar>(relaxed = true)

    private var provider: ExperienceBarProvider? = null

    private var now = 0L

    private var saved: String? = null

    private var writes = 0

    private val store = object : LastGainedStore {
        override fun read(player: Player) = saved

        override fun write(player: Player, id: String) {
            saved = id
            writes++
        }
    }

    private val source = object : LevelExperienceSource {
        override val fixedKey = "skill"

        override val remembersLast = true

        override fun exists(id: String) = id in displays

        override fun display(player: Player, id: String) = displays.getValue(id)
    }

    private val bar = LevelExperienceBar(plugin, source, { now }, store)

    private fun setting(path: String): Any = settings.getValue(path)

    private fun shown() = provider?.render(player)

    private fun load(vararg changes: Pair<String, Any>) {
        settings += changes
        bar.reload()
    }

    @BeforeEach
    fun mockBars() {
        mockkStatic(ExperienceBars::class)
        every { ExperienceBars.register(any(), any(), any(), any()) } answers {
            provider = lastArg()
            registered
        }
        every { ExperienceBars.refresh(any()) } returns Unit
    }

    @AfterEach
    fun unmockBars() {
        unmockkStatic(ExperienceBars::class)
    }

    @Test
    fun `disabled does not register`() {
        load("enabled" to false)

        assertNull(provider)
    }

    @Test
    fun `registers with priority`() {
        load("priority" to 70)

        verify { ExperienceBars.register(plugin, "level", 70, any()) }
    }

    @Test
    fun `reload off unregisters`() {
        load()
        load("enabled" to false)
        load()

        verify(exactly = 1) { registered.unregister() }
    }

    @Test
    fun `unknown mode stays off`() {
        load("mode" to "permenant")

        assertNull(provider)
        assertTrue(logRecords.single().message.contains("permenant"))
    }

    @Test
    fun `unknown fixed id stays off`() {
        load("skill" to "nope")

        assertNull(provider)
        assertTrue(logRecords.single().message.contains("nope"))
    }

    @Test
    fun `temporary shows then ends`() {
        load()
        bar.onGain(player, "a")

        now = 2499
        assertEquals(displays["a"], shown())

        now = 2500
        assertNull(shown())
    }

    @Test
    fun `gain restarts the duration`() {
        load()
        bar.onGain(player, "a")
        now = 2000
        bar.onGain(player, "a")

        now = 4499
        assertEquals(displays["a"], shown())

        now = 4500
        assertNull(shown())
    }

    @Test
    fun `zero duration never shows`() {
        load("duration" to 0)
        bar.onGain(player, "a")

        assertNull(shown())
    }

    @Test
    fun `latest gain replaces`() {
        load()
        bar.onGain(player, "a")
        bar.onGain(player, "b")

        assertEquals(displays["b"], shown())
    }

    @Test
    fun `fixed id ignores others`() {
        load("skill" to "a")
        bar.onGain(player, "b")
        assertNull(shown())

        load("mode" to "permanent")
        assertEquals(displays["a"], shown())
    }

    @Test
    fun `new fixed id hides old gain`() {
        load()
        bar.onGain(player, "a")
        load("skill" to "b")

        assertNull(shown())
    }

    @Test
    fun `permanent shows last gained`() {
        load("mode" to "permanent")
        assertNull(shown())

        bar.onGain(player, "a")
        assertEquals(displays["a"], shown())
    }

    @Test
    fun `permanent reads saved id`() {
        saved = "a"
        load("mode" to "permanent")

        assertEquals(displays["a"], shown())
    }

    @Test
    fun `deleted saved id shows real`() {
        saved = "gone"
        load("mode" to "permanent")

        assertNull(shown())
    }

    @Test
    fun `store written on change only`() {
        load()
        bar.onGain(player, "a")
        bar.onGain(player, "a")

        assertEquals(1, writes)
    }
}
