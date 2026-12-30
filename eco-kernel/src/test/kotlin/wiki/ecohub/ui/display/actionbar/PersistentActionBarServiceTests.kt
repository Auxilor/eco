package wiki.ecohub.ui.display.actionbar

import io.mockk.every
import io.mockk.mockk
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger

class PersistentActionBarServiceTests {
    private var now = 1_000_000L

    private val sent = CopyOnWriteArrayList<Component>()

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

    private val service = PersistentActionBarService(logger, { now }) { _, component -> sent += component }

    private val plugin = mockk<EcoPlugin> { every { getID() } returns "test" }

    private val otherPlugin = mockk<EcoPlugin> { every { getID() } returns "other" }

    private val player = mockk<Player> { every { uniqueId } returns UUID.randomUUID() }

    private val first = Component.text("first")

    private val second = Component.text("second")

    private fun tickAfter(millis: Long) {
        now += millis
        service.tick(player)
    }

    @Test
    fun `highest priority wins`() {
        service.register(plugin, "low", 10) { first }
        service.register(plugin, "high", 20) { second }

        service.tick(player)

        assertEquals(listOf(second), sent)
    }

    @Test
    @DisplayName("ties go to the bar registered first")
    fun `ties go bar registered first`() {
        service.register(plugin, "a", 10) { first }
        service.register(plugin, "b", 10) { second }

        service.tick(player)

        assertEquals(listOf(first), sent)
    }

    @Test
    @DisplayName("inactive bar falls through to lower priority")
    fun `inactive bar falls through`() {
        service.register(plugin, "low", 10) { first }
        service.register(plugin, "high", 20) { null }

        service.tick(player)

        assertEquals(listOf(first), sent)
    }

    @Test
    @DisplayName("throwing provider is skipped and logged once")
    fun `throwing provider skipped`() {
        service.register(plugin, "low", 10) { first }
        service.register(plugin, "broken", 20) { error("broken") }

        service.tick(player)
        tickAfter(2000)

        assertEquals(listOf(first, first), sent)
        assertEquals(1, logRecords.size)
    }

    @Test
    fun `unchanged bar is not resent`() {
        service.register(plugin, "bar", 10) { first }

        service.tick(player)
        tickAfter(250)
        tickAfter(250)

        assertEquals(listOf(first), sent)
    }

    @Test
    fun `changed bar is resent`() {
        var shown = first
        service.register(plugin, "bar", 10) { shown }

        service.tick(player)
        shown = second
        tickAfter(250)

        assertEquals(listOf(first, second), sent)
    }

    @Test
    @DisplayName("unchanged bar is kept alive every 2000 ms")
    fun `unchanged bar kept alive 2000`() {
        service.register(plugin, "bar", 10) { first }

        service.tick(player)
        tickAfter(1999)
        tickAfter(1)

        assertEquals(listOf(first, first), sent)
    }

    @Test
    fun `refresh forces a send`() {
        service.register(plugin, "bar", 10) { first }

        service.tick(player)
        service.refresh(player)
        tickAfter(250)
        tickAfter(250)

        assertEquals(listOf(first, first), sent)
    }

    @Test
    @DisplayName("foreign bar pauses for 2700 ms then sends at once")
    fun `foreign bar pauses 2700 ms`() {
        service.register(plugin, "bar", 10) { first }

        service.tick(player)
        now += 500
        service.onForeignActionBar(player)
        tickAfter(2699)
        tickAfter(1)

        assertEquals(listOf(first, first), sent)
    }

    @Test
    @DisplayName("own send within 50 ms is not foreign")
    fun `own send within 50 ms not`() {
        var shown = first
        service.register(plugin, "bar", 10) { shown }

        service.tick(player)
        now += 49
        service.onForeignActionBar(player)
        shown = second
        tickAfter(201)

        assertEquals(listOf(first, second), sent)
    }

    @Test
    @DisplayName("one empty send when every bar goes inactive")
    fun `one empty send bar goes`() {
        var active = true
        service.register(plugin, "bar", 10) { if (active) first else null }

        service.tick(player)
        active = false
        tickAfter(250)
        tickAfter(2500)

        assertEquals(listOf(first, Component.empty()), sent)
    }

    @Test
    @DisplayName("unregister clears shown bar once")
    fun `unregister clears shown bar`() {
        val bar = service.register(plugin, "bar", 10) { first }

        service.tick(player)
        bar.unregister()
        tickAfter(250)
        tickAfter(250)

        assertEquals(listOf(first, Component.empty()), sent)
    }

    @Test
    @DisplayName("registering the same key replaces the bar")
    fun `registering same key replaces`() {
        service.register(plugin, "bar", 10) { first }
        service.register(plugin, "bar", 10) { second }
        service.register(otherPlugin, "bar", 5) { first }

        service.tick(player)

        assertEquals(listOf(second), sent)
    }

    @Test
    @DisplayName("unregister of a replaced bar keeps the replacement")
    fun `unregister replaced bar keeps`() {
        val old = service.register(plugin, "bar", 10) { first }
        service.register(plugin, "bar", 10) { second }

        old.unregister()
        service.tick(player)

        assertEquals(listOf(second), sent)
    }

    @Test
    @DisplayName("unregisterAll removes only that plugin's bars")
    fun `unregisterAll removes only`() {
        service.register(plugin, "high", 20) { first }
        service.register(otherPlugin, "low", 10) { second }

        service.unregisterAll(plugin)
        service.tick(player)

        assertEquals(listOf(second), sent)
    }

    @Test
    @DisplayName("removing a player resets their state")
    fun `removing player resets their`() {
        service.register(plugin, "bar", 10) { first }

        service.tick(player)
        service.remove(player)
        tickAfter(250)

        assertEquals(listOf(first, first), sent)
    }

    @Test
    @DisplayName("foreign bar with no bars registered does nothing")
    fun `foreign bar no bars registered`() {
        service.onForeignActionBar(player)
        service.register(plugin, "bar", 10) { first }

        tickAfter(250)

        assertEquals(listOf(first), sent)
    }

    @Test
    @DisplayName("pause end with no active bar sends nothing")
    fun `pause end no active bar sends`() {
        var active = true
        service.register(plugin, "bar", 10) { if (active) first else null }

        service.tick(player)
        now += 100
        service.onForeignActionBar(player)
        active = false
        tickAfter(2700)
        tickAfter(250)

        assertEquals(listOf(first), sent)
    }

    @Test
    @DisplayName("tick with no bars sends nothing")
    fun `tick no bars sends nothing`() {
        service.tick(player)
        tickAfter(2000)

        assertEquals(emptyList<Component>(), sent)
    }
}
