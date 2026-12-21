package com.willfp.eco.internal.spigot.experience

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.experience.ExperienceBarDisplay
import io.mockk.every
import io.mockk.mockk
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ExperienceBarServiceTests {
    private val sent = CopyOnWriteArrayList<ExperienceBarDisplay?>()

    private val logRecords = CopyOnWriteArrayList<LogRecord>()

    private val logger = Logger.getAnonymousLogger().apply {
        useParentHandlers = false
        addHandler(object : Handler() {
            override fun publish(record: LogRecord) {
                logRecords += record
            }

            override fun flush() = Unit

            override fun close() = Unit
        })
    }

    private lateinit var service: ExperienceBarService

    private val plugin = mockk<EcoPlugin> { every { id } returns "test" }

    private val otherPlugin = mockk<EcoPlugin> { every { id } returns "other" }

    private val player = mockk<Player> { every { uniqueId } returns UUID.randomUUID() }

    private val first = ExperienceBarDisplay(0.25f, 1)

    private val second = ExperienceBarDisplay(0.5f, 2)

    @BeforeEach
    fun createService() {
        service = ExperienceBarService(logger) { sent += service.displayFor(it) }
    }

    @Test
    fun `highest priority wins`() {
        service.register(plugin, "low", 10) { first }
        service.register(plugin, "high", 20) { second }

        service.update(player)

        assertEquals(second, service.displayFor(player))
    }

    @Test
    fun `ties go to first registered`() {
        service.register(plugin, "a", 10) { first }
        service.register(plugin, "b", 10) { second }

        service.update(player)

        assertEquals(first, service.displayFor(player))
    }

    @Test
    fun `inactive bar falls through`() {
        service.register(plugin, "low", 10) { first }
        service.register(plugin, "high", 20) { null }

        service.update(player)

        assertEquals(first, service.displayFor(player))
    }

    @Test
    fun `same id replaces the bar`() {
        val old = service.register(plugin, "a", 20) { first }
        service.register(plugin, "a", 10) { second }
        old.unregister()

        service.update(player)

        assertEquals(second, service.displayFor(player))
    }

    @Test
    fun `unchanged is sent once`() {
        service.register(plugin, "a", 10) { ExperienceBarDisplay(0.25f, 1) }

        service.update(player)
        service.update(player)

        assertEquals(listOf<ExperienceBarDisplay?>(first), sent)
    }

    @Test
    fun `ending sends real xp`() {
        var shown: ExperienceBarDisplay? = first
        service.register(plugin, "a", 10) { shown }

        service.update(player)
        shown = null
        service.update(player)
        service.update(player)

        assertEquals(listOf(first, null), sent)
    }

    @Test
    fun `unregister ends the override`() {
        val bar = service.register(plugin, "a", 10) { first }

        service.update(player)
        bar.unregister()
        service.update(player)

        assertEquals(listOf(first, null), sent)
    }

    @Test
    fun `unregister all by plugin`() {
        service.register(plugin, "high", 20) { first }
        service.register(otherPlugin, "low", 10) { second }

        service.unregisterAll(plugin)
        service.update(player)

        assertEquals(second, service.displayFor(player))
    }

    @Test
    fun `suspend shows real xp`() {
        service.register(plugin, "a", 10) { first }
        service.update(player)

        service.setSuspended(player, true)
        assertNull(service.displayFor(player))

        service.update(player)
        assertEquals(listOf(first, null), sent)

        service.setSuspended(player, false)
        assertEquals(listOf(first, null, first), sent)
    }

    @Test
    fun `throwing bar logs once`() {
        service.register(plugin, "low", 10) { first }
        service.register(plugin, "broken", 20) { error("broken") }

        service.update(player)
        service.update(player)

        assertEquals(first, service.displayFor(player))
        assertEquals(1, logRecords.size)
    }

    @Test
    fun `no bars sends nothing`() {
        service.update(player)
        service.setSuspended(player, true)
        service.setSuspended(player, false)

        assertEquals(emptyList<ExperienceBarDisplay?>(), sent)
    }

    @Test
    fun `display clamps values`() {
        assertEquals(ExperienceBarDisplay(0f, 0), ExperienceBarDisplay(Float.NaN, -1))
        assertEquals(ExperienceBarDisplay(1f, 3), ExperienceBarDisplay(1.5f, 3))
    }
}
