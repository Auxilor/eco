package com.willfp.eco.internal.spigot.bossbar

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.bossbar.TemporaryBossBar
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarStyle
import org.bukkit.boss.KeyedBossBar
import org.bukkit.entity.Player

/**
 * The server-wide registry of keyed boss bars.
 */
interface BossBarRegistry {
    fun get(key: NamespacedKey): KeyedBossBar?

    fun create(key: NamespacedKey, title: String, color: BarColor, style: BarStyle): KeyedBossBar

    fun remove(key: NamespacedKey)
}

private object BukkitBossBarRegistry : BossBarRegistry {
    override fun get(key: NamespacedKey): KeyedBossBar? = Bukkit.getBossBar(key)

    override fun create(key: NamespacedKey, title: String, color: BarColor, style: BarStyle): KeyedBossBar =
        Bukkit.createBossBar(key, title, color, style)

    override fun remove(key: NamespacedKey) {
        Bukkit.removeBossBar(key)
    }
}

/**
 * Shows temporary boss bars and removes them once they expire.
 *
 * Keyed boss bars live in a server-wide registry, which the global region owns on Folia, so
 * every change runs on the global scheduler.
 */
class TemporaryBossBarService(
    private val plugin: EcoPlugin,
    private val registry: BossBarRegistry = BukkitBossBarRegistry,
    private val clock: () -> Long = System::currentTimeMillis
) {
    private val expiries = ConcurrentHashMap<NamespacedKey, Long>()

    fun show(owner: EcoPlugin, player: Player, id: String, bar: TemporaryBossBar) {
        val key = keyFor(owner, player, id)

        plugin.scheduler.global().run {
            val bossBar = registry.get(key) ?: registry.create(key, bar.title, bar.color, bar.style)

            bossBar.setTitle(bar.title)
            bossBar.color = bar.color
            bossBar.style = bar.style
            bossBar.progress = bar.progress.coerceIn(minimumValue = 0.0, maximumValue = 1.0)
            bossBar.addPlayer(player)

            expiries[key] = clock() + bar.durationMillis
        }
    }

    fun tick() {
        val now = clock()

        removeWhere { _, expiry -> now > expiry }
    }

    fun unregisterAll(owner: EcoPlugin) {
        val namespace = owner.id

        plugin.scheduler.global().run {
            removeWhere { key, _ -> key.namespace == namespace }
        }
    }

    private fun removeWhere(predicate: (NamespacedKey, Long) -> Boolean) {
        val iterator = expiries.entries.iterator()

        while (iterator.hasNext()) {
            val (key, expiry) = iterator.next()

            if (predicate(key, expiry)) {
                iterator.remove()
                registry.get(key)?.removeAll()
                registry.remove(key)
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
