package com.willfp.eco.internal.spigot.experience

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.experience.ExperienceBar
import com.willfp.eco.core.experience.ExperienceBarDisplay
import com.willfp.eco.core.experience.ExperienceBarProvider
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.logging.Level
import java.util.logging.Logger
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player

/**
 * Picks each player's highest priority experience bar. Outgoing experience packets are rewritten
 * with [displayFor], so every change is applied by sending the player's real experience again.
 */
class ExperienceBarService(
    private val logger: Logger,
    private val sendReal: (Player) -> Unit = {
        it.sendExperienceChange(it.exp.coerceIn(minimumValue = 0f, maximumValue = 1f), it.level)
    }
) {
    private val registryLock = Any()

    private val bars = ConcurrentHashMap<NamespacedKey, EcoExperienceBar>()

    private val failedBars: MutableSet<NamespacedKey> = ConcurrentHashMap.newKeySet()

    private val states = ConcurrentHashMap<UUID, ExperienceBarState>()

    private val registrations = AtomicLong()

    @Volatile
    private var orderedBars = emptyList<EcoExperienceBar>()

    fun register(
        plugin: EcoPlugin,
        id: String,
        priority: Int,
        provider: ExperienceBarProvider
    ): ExperienceBar {
        val bar = EcoExperienceBar(
            NamespacedKey(plugin.id, id),
            plugin,
            priority,
            provider,
            registrations.incrementAndGet(),
            this
        )

        synchronized(registryLock) {
            bars[bar.key] = bar
            failedBars.remove(bar.key)
            reorder()
        }

        return bar
    }

    fun unregister(bar: EcoExperienceBar) {
        synchronized(registryLock) {
            if (bars.remove(bar.key, bar)) {
                reorder()
            }
        }
    }

    fun unregisterAll(plugin: EcoPlugin) {
        synchronized(registryLock) {
            if (bars.values.removeIf { it.plugin == plugin }) {
                reorder()
            }
        }
    }

    /**
     * The display to rewrite the player's experience packets with. Safe to call from any thread.
     */
    fun displayFor(player: Player): ExperienceBarDisplay? = states[player.uniqueId]?.display

    fun update(player: Player) {
        if (orderedBars.isEmpty() && displayFor(player) == null) {
            return
        }

        val state = stateOf(player)

        show(player, state, if (state.suspended) null else orderedBars.firstNotNullOfOrNull { it.render(player) })
    }

    /**
     * Set if the player sees their real experience whatever bars are active.
     */
    fun setSuspended(player: Player, suspended: Boolean) {
        stateOf(player).suspended = suspended
        update(player)
    }

    fun remove(player: Player) {
        states.remove(player.uniqueId)
    }

    private fun show(player: Player, state: ExperienceBarState, display: ExperienceBarDisplay?) {
        if (state.display == display) {
            return
        }

        state.display = display
        sendReal(player)
    }

    private fun EcoExperienceBar.render(player: Player): ExperienceBarDisplay? {
        return runCatching { provider.render(player) }
            .onFailure { exception ->
                if (failedBars.add(key)) {
                    logger.log(Level.WARNING, "Experience bar $key failed to render", exception)
                }
            }
            .getOrNull()
    }

    private fun stateOf(player: Player) =
        states.computeIfAbsent(player.uniqueId) { ExperienceBarState() }

    private fun reorder() {
        orderedBars = bars.values.sortedWith(
            compareByDescending<EcoExperienceBar> { it.priority }.thenBy { it.registrationOrder }
        )
    }

    companion object {
        const val TICK_INTERVAL = 5L
    }
}
