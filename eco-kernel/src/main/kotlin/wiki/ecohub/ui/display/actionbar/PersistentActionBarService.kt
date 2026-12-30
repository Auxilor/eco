package wiki.ecohub.ui.display.actionbar

import net.kyori.adventure.text.Component
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.util.attempt
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Picks and sends each player's highest priority persistent action bar, yielding to any other
 * action bar message for a few seconds.
 */
class PersistentActionBarService(
    private val logger: Logger,
    private val clock: () -> Long = System::currentTimeMillis,
    private val sender: (Player, Component) -> Unit = { player, component ->
        player.asAudience().sendActionBar(component)
    }
) {
    private val bars = ConcurrentHashMap<NamespacedKey, EcoPersistentActionBar>()

    private val failedBars: MutableSet<NamespacedKey> = ConcurrentHashMap.newKeySet()

    private val states = ConcurrentHashMap<UUID, PersistentActionBarState>()

    private val registrations = AtomicLong()

    @Volatile
    private var orderedBars = emptyList<EcoPersistentActionBar>()

    /**
     * Register a bar, replacing any bar with the same key.
     *
     * @param plugin The plugin that owns the bar.
     * @param id The ID of the bar, unique within the plugin.
     * @param priority The priority. Higher priorities show over lower ones.
     * @param provider The provider of the bar.
     * @return The bar.
     */
    fun register(
        plugin: EcoPlugin,
        id: String,
        priority: Int,
        provider: ActionBarProvider
    ): PersistentActionBar {
        val bar = EcoPersistentActionBar(
            NamespacedKey(plugin.getID(), id),
            plugin,
            priority,
            provider,
            registrations.incrementAndGet(),
            this
        )

        bars[bar.getKey()] = bar
        failedBars.remove(bar.getKey())
        reorder()

        return bar
    }

    /**
     * Unregister a bar, if it is still the one registered under its key.
     *
     * @param bar The bar.
     */
    fun unregister(bar: EcoPersistentActionBar) {
        if (bars.remove(bar.getKey(), bar)) {
            reorder()
        }
    }

    /**
     * Unregister every bar a plugin owns.
     *
     * @param plugin The plugin.
     */
    fun unregisterAll(plugin: EcoPlugin) {
        if (bars.values.removeIf { it.getPlugin() == plugin }) {
            reorder()
        }
    }

    /**
     * Make the next tick send the player's bar, even if it has not changed.
     *
     * @param player The player.
     */
    fun refresh(player: Player) {
        stateOf(player).forceRefresh = true
    }

    /**
     * Forget a player's state, such as when they quit.
     *
     * @param player The player.
     */
    fun remove(player: Player) {
        states.remove(player.uniqueId)
    }

    /**
     * Pause bars for a player because another action bar message was sent to them.
     *
     * Messages sent by this service are ignored.
     *
     * @param player The player.
     */
    fun onForeignActionBar(player: Player) {
        if (orderedBars.isEmpty()) {
            return
        }

        val state = stateOf(player)
        val now = clock()

        if (now - state.selfSendAt < SELF_SEND_MILLIS) {
            return
        }

        state.pausedUntil = now + PAUSE_MILLIS
        state.lastComponent = null
        state.lastBarKey = null
    }

    /**
     * Render and send a player's highest priority bar, if it changed or needs keeping alive.
     *
     * Clears the action bar once no bar is active. Does nothing while paused.
     *
     * @param player The player.
     */
    fun tick(player: Player) {
        val candidates = orderedBars

        if (candidates.isEmpty() && states[player.uniqueId]?.lastComponent == null) {
            return
        }

        val state = stateOf(player)
        val now = clock()

        if (now < state.pausedUntil) {
            return
        }

        for (bar in candidates) {
            val component = bar.render(player) ?: continue

            val hasChanged = bar.getKey() != state.lastBarKey || component != state.lastComponent

            if (hasChanged || state.forceRefresh || now - state.lastSentAt >= KEEP_ALIVE_MILLIS) {
                send(player, state, bar.getKey(), component, now)
            }

            return
        }

        val last = state.lastComponent

        if (last != null && last != Component.empty()) {
            send(player, state, null, Component.empty(), now)
        }
    }

    private fun send(
        player: Player,
        state: PersistentActionBarState,
        key: NamespacedKey?,
        component: Component,
        now: Long
    ) {
        state.selfSendAt = now
        sender(player, component)
        state.lastComponent = component
        state.lastBarKey = key
        state.lastSentAt = now
        state.forceRefresh = false
    }

    private fun EcoPersistentActionBar.render(player: Player): Component? {
        return attempt {
            provider.render(player)
        }.getOrElse { exception ->
            if (failedBars.add(getKey())) {
                logger.log(Level.WARNING, "Persistent action bar ${getKey()} failed to render", exception)
            }
            null
        }
    }

    private fun stateOf(player: Player) =
        states.computeIfAbsent(player.uniqueId) { PersistentActionBarState() }

    private fun reorder() {
        orderedBars = bars.values.sortedWith(
            compareByDescending<EcoPersistentActionBar> { it.getPriority() }.thenBy { it.registrationOrder }
        )
    }

    /**
     * Static members of [PersistentActionBarService].
     */
    companion object {
        /**
         * The interval between ticks, in ticks.
         */
        const val TICK_INTERVAL = 5L

        private const val KEEP_ALIVE_MILLIS = 2000L

        private const val PAUSE_MILLIS = 2700L

        private const val SELF_SEND_MILLIS = 50L
    }
}
