package com.willfp.eco.internal.spigot.bossbar

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.bossbar.TemporaryBossBar
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarStyle
import org.bukkit.boss.BossBar
import org.bukkit.entity.Player

/**
 * Shows temporary boss bars and removes them once they expire.
 *
 * Bars are not keyed, so the server never saves them and a restart cannot bring one back
 * without its expiry. Every change runs on the global scheduler.
 */
class TemporaryBossBarService(
    private val plugin: EcoPlugin,
    private val createBar: (String, BarColor, BarStyle) -> BossBar = { title, color, style ->
        Bukkit.createBossBar(title, color, style)
    },
    private val clock: () -> Long = System::currentTimeMillis
) {
    private class ShownBar(val bossBar: BossBar, val expiry: Long)

    private val shownBars = ConcurrentHashMap<NamespacedKey, ShownBar>()

    fun show(owner: EcoPlugin, player: Player, id: String, bar: TemporaryBossBar) {
        val key = keyFor(owner, player, id)

        plugin.scheduler.global().run {
            val bossBar = shownBars[key]?.bossBar ?: createBar(bar.title, bar.color, bar.style)

            bossBar.setTitle(bar.title)
            bossBar.color = bar.color
            bossBar.style = bar.style
            bossBar.progress = if (bar.progress.isNaN()) {
                0.0
            } else {
                bar.progress.coerceIn(minimumValue = 0.0, maximumValue = 1.0)
            }
            bossBar.addPlayer(player)

            shownBars[key] = ShownBar(bossBar, clock() + bar.durationMillis)
        }
    }

    fun tick() {
        val now = clock()

        removeWhere { _, shownBar -> now > shownBar.expiry }
    }

    fun unregisterAll(owner: EcoPlugin) {
        val namespace = owner.id

        plugin.scheduler.global().run {
            removeWhere { key, _ -> key.namespace == namespace }
        }
    }

    /**
     * Removes every bar straight away, for when eco itself shuts down and its scheduler is gone.
     */
    fun removeAll() {
        removeWhere { _, _ -> true }
    }

    private fun removeWhere(predicate: (NamespacedKey, ShownBar) -> Boolean) {
        val iterator = shownBars.entries.iterator()

        while (iterator.hasNext()) {
            val (key, shownBar) = iterator.next()

            if (predicate(key, shownBar)) {
                iterator.remove()
                shownBar.bossBar.removeAll()
            }
        }
    }

    companion object {
        const val TICK_INTERVAL = 5L

        internal fun keyFor(owner: EcoPlugin, player: Player, id: String): NamespacedKey =
            NamespacedKey(
                owner.id,
                UUID.nameUUIDFromBytes("${player.uniqueId}_$id".toByteArray()).toString()
            )
    }
}
