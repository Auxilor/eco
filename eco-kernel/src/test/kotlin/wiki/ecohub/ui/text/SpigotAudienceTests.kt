package wiki.ecohub.ui.text

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import net.kyori.adventure.title.Title
import net.kyori.adventure.title.TitlePart
import org.bukkit.Bukkit
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarStyle
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.ui.display.bossbar.SpigotBossBars
import java.time.Duration
import org.bukkit.boss.BossBar as BukkitBossBar
import java.util.concurrent.CopyOnWriteArrayList

class SpigotAudienceTests {
    private val player = mockk<Player>(relaxed = true)

    private val viewers = CopyOnWriteArrayList<Player>()

    private val bukkitBar = mockk<BukkitBossBar>(relaxed = true) {
        every { players } answers { viewers.toList() }
        every { addPlayer(any()) } answers { viewers += firstArg<Player>() }
        every { removePlayer(any()) } answers { viewers -= firstArg<Player>() }
    }

    private val bar = BossBar.bossBar(Component.text("Old"), 0.5f, BossBar.Color.RED, BossBar.Overlay.NOTCHED_6)

    private val audience = SpigotAudience(player, fallback = Audience.empty())

    @BeforeEach
    fun mockServer() {
        mockkStatic(Bukkit::class)
        every { Bukkit.createBossBar(any<String>(), any(), any()) } returns bukkitBar
    }

    @AfterEach
    fun unmockServer() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `title goes through Spigot`() {
        val times = Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofSeconds(1))
        audience.showTitle(Title.title(Component.text("Top"), Component.text("Bottom"), times))

        verify { player.sendTitle("Top", "Bottom", 10, 60, 20) }
    }

    @Test
    fun `title part leaves the rest`() {
        audience.sendTitlePart(TitlePart.SUBTITLE, Component.text("Bottom"))

        verify { player.sendTitle(null, "Bottom", -1, -1, -1) }
    }

    @Test
    fun `boss bar follows changes`() {
        audience.showBossBar(bar)
        bar.name(Component.text("New")).progress(1f).color(BossBar.Color.BLUE)

        verify {
            Bukkit.createBossBar("Old", BarColor.RED, BarStyle.SEGMENTED_6)
            bukkitBar.addPlayer(player)
            bukkitBar.setTitle("New")
            bukkitBar.progress = 1.0
            bukkitBar.color = BarColor.BLUE
        }
    }

    @Test
    fun `hidden boss bar is let go`() {
        audience.showBossBar(bar)
        audience.hideBossBar(bar)
        bar.name(Component.text("New"))

        verify(exactly = 0) { bukkitBar.setTitle("New") }
    }

    @Test
    fun `leaving player loses bars`() {
        audience.showBossBar(bar)
        SpigotBossBars.hideAll(player)

        verify { bukkitBar.removePlayer(player) }
    }
}
