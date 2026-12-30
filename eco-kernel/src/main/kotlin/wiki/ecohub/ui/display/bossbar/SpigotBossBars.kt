package wiki.ecohub.ui.display.bossbar

import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarFlag
import org.bukkit.boss.BarStyle
import org.bukkit.entity.Player
import wiki.ecohub.ui.text.toLegacy
import java.util.concurrent.ConcurrentHashMap
import org.bukkit.boss.BossBar as BukkitBossBar

private val BossBar.Color.bukkit: BarColor
    get() = BarColor.valueOf(name)

private val BossBar.Overlay.bukkit: BarStyle
    get() = when (this) {
        BossBar.Overlay.PROGRESS -> BarStyle.SOLID
        BossBar.Overlay.NOTCHED_6 -> BarStyle.SEGMENTED_6
        BossBar.Overlay.NOTCHED_10 -> BarStyle.SEGMENTED_10
        BossBar.Overlay.NOTCHED_12 -> BarStyle.SEGMENTED_12
        BossBar.Overlay.NOTCHED_20 -> BarStyle.SEGMENTED_20
    }

private val BossBar.Flag.bukkit: BarFlag
    get() = when (this) {
        BossBar.Flag.DARKEN_SCREEN -> BarFlag.DARKEN_SKY
        BossBar.Flag.PLAY_BOSS_MUSIC -> BarFlag.PLAY_BOSS_MUSIC
        BossBar.Flag.CREATE_WORLD_FOG -> BarFlag.CREATE_FOG
    }

/**
 * Shows Adventure boss bars on Spigot, each through a Bukkit boss bar that follows its changes.
 *
 * A Bukkit bar exists for as long as at least one player sees it.
 */
internal object SpigotBossBars {
    private val shown = ConcurrentHashMap<BossBar, BukkitBossBar>()

    /**
     * Copies every change of an Adventure bar to the Bukkit bar showing it.
     */
    private val mirror = object : BossBar.Listener {
        override fun bossBarNameChanged(bar: BossBar, oldName: Component, newName: Component) {
            shown[bar]?.setTitle(newName.toLegacy())
        }

        override fun bossBarProgressChanged(bar: BossBar, oldProgress: Float, newProgress: Float) {
            shown[bar]?.progress = newProgress.toDouble()
        }

        override fun bossBarColorChanged(bar: BossBar, oldColor: BossBar.Color, newColor: BossBar.Color) {
            shown[bar]?.color = newColor.bukkit
        }

        override fun bossBarOverlayChanged(bar: BossBar, oldOverlay: BossBar.Overlay, newOverlay: BossBar.Overlay) {
            shown[bar]?.style = newOverlay.bukkit
        }

        override fun bossBarFlagsChanged(
            bar: BossBar,
            flagsAdded: Set<BossBar.Flag>,
            flagsRemoved: Set<BossBar.Flag>
        ) {
            val bukkitBar = shown[bar] ?: return
            flagsAdded.forEach { bukkitBar.addFlag(it.bukkit) }
            flagsRemoved.forEach { bukkitBar.removeFlag(it.bukkit) }
        }
    }

    /**
     * Show a boss bar to a player.
     *
     * @param player The player.
     * @param bar The boss bar.
     */
    fun show(player: Player, bar: BossBar) {
        shown.compute(bar) { _, existing -> (existing ?: create(bar)).apply { addPlayer(player) } }
    }

    /**
     * Hide a boss bar from a player. Does nothing if they do not see it.
     *
     * @param player The player.
     * @param bar The boss bar.
     */
    fun hide(player: Player, bar: BossBar) {
        shown.computeIfPresent(bar) { _, bukkitBar ->
            bukkitBar.removePlayer(player)

            if (bukkitBar.players.isEmpty()) {
                bar.removeListener(mirror)
                null
            } else {
                bukkitBar
            }
        }
    }

    /**
     * Hide every boss bar from a player who is leaving.
     *
     * @param player The player.
     */
    fun hideAll(player: Player) {
        for (bar in shown.keys) {
            hide(player, bar)
        }
    }

    private fun create(bar: BossBar): BukkitBossBar {

        return Bukkit.createBossBar(bar.name().toLegacy(), bar.color().bukkit, bar.overlay().bukkit).apply {
            bar.flags().forEach { addFlag(it.bukkit) }
            progress = bar.progress().toDouble()
            bar.addListener(mirror)
        }
    }
}
