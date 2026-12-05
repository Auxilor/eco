package com.willfp.eco.internal.spigot.bossbar

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.bossbar.TemporaryBossBar
import com.willfp.eco.core.scheduling.Scheduler
import com.willfp.eco.core.scheduling.TaskContext
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarStyle
import org.bukkit.boss.BossBar
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TemporaryBossBarServiceTests {
    private var now = 1_000_000L

    private val bossBars = CopyOnWriteArrayList<BossBar>()

    private val global = mockk<TaskContext> {
        every { run(any<Runnable>()) } answers {
            firstArg<Runnable>().run()
            mockk(relaxed = true)
        }
    }

    private val ecoPlugin = mockk<EcoPlugin> {
        every { id } returns "eco"
        every { scheduler } returns mockk<Scheduler> { every { global() } returns global }
    }

    private val owner = mockk<EcoPlugin> { every { id } returns "test" }

    private val otherOwner = mockk<EcoPlugin> { every { id } returns "other" }

    private val player = mockk<Player> { every { uniqueId } returns UUID.randomUUID() }

    private val service = TemporaryBossBarService(
        ecoPlugin,
        { _, _, _ ->
            mockk<BossBar>(relaxed = true).also { bossBar ->
                bossBars += bossBar
                every { bossBar.removeAll() } answers { bossBars -= bossBar }
            }
        }
    ) { now }

    private fun bar(title: String, progress: Double = 0.5) =
        TemporaryBossBar(title, progress, BarColor.BLUE, BarStyle.SOLID, 1000)

    @Test
    fun `same id reuses the bar`() {
        service.show(owner, player, "mining", bar("first"))
        service.show(owner, player, "mining", bar("second"))

        assertEquals(1, bossBars.size)
        verify { bossBars.single().setTitle("second") }
    }

    @Test
    fun `progress is clamped`() {
        service.show(owner, player, "mining", bar("title", progress = 1.5))

        verify { bossBars.single().progress = 1.0 }
    }

    @Test
    fun `nan progress shows empty`() {
        service.show(owner, player, "mining", bar("title", progress = Double.NaN))

        verify { bossBars.single().progress = 0.0 }
    }

    @Test
    fun `bar expires after duration`() {
        service.show(owner, player, "mining", bar("title"))

        now += 1000
        service.tick()
        assertEquals(1, bossBars.size)

        now += 1
        service.tick()
        assertEquals(0, bossBars.size)
    }

    @Test
    fun `showing again restarts timer`() {
        service.show(owner, player, "mining", bar("title"))
        now += 800
        service.show(owner, player, "mining", bar("title"))
        now += 800

        service.tick()

        assertEquals(1, bossBars.size)
    }

    @Test
    fun `unregister removes owner bars`() {
        service.show(owner, player, "mining", bar("title"))
        service.show(otherOwner, player, "mining", bar("title"))

        val otherBar = bossBars.last()

        service.unregisterAll(owner)

        assertEquals(listOf(otherBar), bossBars)
    }

    @Test
    fun `remove all clears every bar`() {
        service.show(owner, player, "mining", bar("title"))
        service.show(otherOwner, player, "mining", bar("title"))

        service.removeAll()

        assertEquals(0, bossBars.size)
    }
}
