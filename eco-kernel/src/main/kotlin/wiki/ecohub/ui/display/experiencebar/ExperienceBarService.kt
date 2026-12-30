package wiki.ecohub.ui.display.experiencebar

import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.util.attempt
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Picks each player's highest priority experience bar. Outgoing experience packets are rewritten
 * with [displayFor], so every change is applied by sending the player's real experience again.
 */
class ExperienceBarService(
    private val logger: Logger,
    private val sendReal: (Player) -> Unit = { player ->
        player.sendExperienceChange(player.exp.coerceIn(minimumValue = 0f, maximumValue = 1f), player.level)
    }
) {
    private val registryLock = Any()

    private val bars = ConcurrentHashMap<NamespacedKey, EcoExperienceBar>()

    private val failedBars: MutableSet<NamespacedKey> = ConcurrentHashMap.newKeySet()

    private val states = ConcurrentHashMap<UUID, ExperienceBarState>()

    private val registrations = AtomicLong()

    @Volatile
    private var orderedBars = emptyList<EcoExperienceBar>()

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
        provider: ExperienceBarProvider
    ): ExperienceBar {
        val bar = EcoExperienceBar(
            NamespacedKey(plugin.getID(), id),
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

    /**
     * Unregister a bar, if it is still the one registered under its key.
     *
     * @param bar The bar.
     */
    fun unregister(bar: EcoExperienceBar) {
        synchronized(registryLock) {
            if (bars.remove(bar.key, bar)) {
                reorder()
            }
        }
    }

    /**
     * Unregister every bar a plugin owns.
     *
     * @param plugin The plugin.
     */
    fun unregisterAll(plugin: EcoPlugin) {
        synchronized(registryLock) {
            if (bars.values.removeIf { it.plugin == plugin }) {
                reorder()
            }
        }
    }

    /**
     * Get the display to rewrite the player's experience packets with. Safe to call from any thread.
     *
     * @param player The player.
     * @return The display, or null to leave the packets alone.
     */
    fun displayFor(player: Player): ExperienceBarDisplay? = states[player.uniqueId]?.display

    /**
     * Render a player's highest priority bar, and send it if it changed.
     *
     * @param player The player.
     */
    fun update(player: Player) {
        if (orderedBars.isEmpty() && displayFor(player) == null) {
            return
        }

        val state = stateOf(player)

        show(player, state, if (state.isSuspended) null else orderedBars.firstNotNullOfOrNull { it.render(player) })
    }

    /**
     * Set if the player sees their real experience whatever bars are active.
     *
     * @param player The player.
     * @param isSuspended If real experience shows.
     */
    fun setSuspended(player: Player, isSuspended: Boolean) {
        stateOf(player).isSuspended = isSuspended
        update(player)
    }

    /**
     * Forget a player's state, such as when they quit.
     *
     * @param player The player.
     */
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
        return attempt {
            provider.render(player)
        }.getOrElse { exception ->
            if (failedBars.add(key)) {
                logger.log(Level.WARNING, "Experience bar $key failed to render", exception)
            }
            null
        }
    }

    private fun stateOf(player: Player) =
        states.computeIfAbsent(player.uniqueId) { ExperienceBarState() }

    private fun reorder() {
        orderedBars = bars.values.sortedWith(
            compareByDescending<EcoExperienceBar> { it.priority }.thenBy { it.registrationOrder }
        )
    }

    /**
     * Static members of [ExperienceBarService].
     */
    companion object {
        /**
         * The interval between updates, in ticks.
         */
        const val TICK_INTERVAL = 5L
    }
}
