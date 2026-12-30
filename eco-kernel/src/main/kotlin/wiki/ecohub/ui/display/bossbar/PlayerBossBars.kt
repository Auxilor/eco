package wiki.ecohub.ui.display.bossbar

import net.kyori.adventure.bossbar.BossBar
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * A boss bar shown to one player under an ID.
 *
 * @property id The ID.
 * @property bossBar The boss bar.
 * @property uuid The player's UUID.
 * @property expiresAt When it is hidden, in epoch milliseconds, or null to keep it until removed.
 */
data class RegistrableBossBar @JvmOverloads constructor(
    val id: String,
    val bossBar: BossBar,
    val uuid: UUID,
    val expiresAt: Long? = null
)

/**
 * Boss bars shown to single players under IDs, such as the effects system's `create_boss_bar` or
 * a skill's XP bar. A player's bars are dropped when they quit, and bars with an expiry are
 * hidden once it passes.
 *
 * Works on Spigot, Paper and Folia: bars are shown and hidden on the thread that owns the player.
 */
object PlayerBossBars : Listener {
    private val registry = ConcurrentHashMap<String, ConcurrentHashMap<UUID, RegistrableBossBar>>()

    /**
     * Show [bossBar] to its player, replacing any bar they already have under its ID.
     *
     * @param bossBar The bar.
     */
    @JvmStatic
    fun register(bossBar: RegistrableBossBar) {
        val previous = registry.getOrPut(bossBar.id) { ConcurrentHashMap() }.put(bossBar.uuid, bossBar)
        val player = Bukkit.getServer().getPlayer(bossBar.uuid) ?: return

        if (previous != null && previous.bossBar !== bossBar.bossBar) {
            player.setBossBarShown(previous.bossBar, shown = false)
        }

        if (previous?.bossBar !== bossBar.bossBar) {
            player.setBossBarShown(bossBar.bossBar, shown = true)
        }
    }

    /**
     * Show the player a bar under [id] for [durationMillis], updating and extending the bar they
     * already have under it rather than stacking a second one.
     *
     * @param player The player.
     * @param id The ID.
     * @param durationMillis How long to show it for.
     * @param create Creates the bar if they have none under [id].
     * @param update Updates the bar, new or existing.
     */
    @JvmStatic
    fun showTemporarily(
        player: Player,
        id: String,
        durationMillis: Long,
        create: () -> BossBar,
        update: (BossBar) -> Unit
    ) {
        val bar = get(id, player.uniqueId)?.bossBar ?: create()
        update(bar)
        register(RegistrableBossBar(id, bar, player.uniqueId, System.currentTimeMillis() + durationMillis))
    }

    /**
     * Hide and forget every player's bar under [id].
     *
     * @param id The ID.
     */
    @JvmStatic
    fun remove(id: String) {
        for (bossBar in registry.remove(id)?.values.orEmpty()) {
            hide(bossBar)
        }
    }

    /**
     * Hide and forget one player's bar under [id].
     *
     * @param id The ID.
     * @param uuid The player's UUID.
     */
    @JvmStatic
    fun remove(id: String, uuid: UUID) {
        val bars = registry[id] ?: return
        bars.remove(uuid)?.let(::hide)

        if (bars.isEmpty()) {
            registry.remove(id, bars)
        }
    }

    /**
     * Hide and forget every bar. Run by eco when it is disabled.
     */
    fun removeAll() {
        for (id in registry.keys.toList()) {
            remove(id)
        }
    }

    /**
     * Change every player's bar under [id].
     *
     * @param id The ID.
     * @param transform The change.
     */
    @JvmStatic
    fun update(id: String, transform: (BossBar) -> Unit) {
        for (bossBar in getByID(id)) {
            transform(bossBar.bossBar)
        }
    }

    /**
     * One player's bar under [id], or null if they have none.
     *
     * @param id The ID.
     * @param uuid The player's UUID.
     * @return The bar.
     */
    @JvmStatic
    fun get(id: String, uuid: UUID): RegistrableBossBar? = registry[id]?.get(uuid)

    /**
     * Every player's bar under [id].
     *
     * @param id The ID.
     * @return The bars.
     */
    @JvmStatic
    fun getByID(id: String): List<RegistrableBossBar> = registry[id]?.values.orEmpty().toList()

    /**
     * Every bar.
     *
     * @return The bars.
     */
    @JvmStatic
    fun values(): List<RegistrableBossBar> = registry.values.flatMap { it.values }

    /**
     * Hide bars whose expiry has passed. Run by eco.
     */
    fun removeExpired() {
        val now = System.currentTimeMillis()

        for (bossBar in values()) {
            val expiresAt = bossBar.expiresAt ?: continue

            if (now >= expiresAt && registry[bossBar.id]?.remove(bossBar.uuid, bossBar) == true) {
                hide(bossBar)
            }
        }
    }

    /**
     * Drop every bar of a player who quit.
     *
     * @param event The event.
     */
    @EventHandler
    fun handleQuit(event: PlayerQuitEvent) {
        for (bars in registry.values) {
            bars.remove(event.player.uniqueId)
        }

        SpigotBossBars.hideAll(event.player)
    }

    private fun hide(bossBar: RegistrableBossBar) {
        Bukkit.getServer().getPlayer(bossBar.uuid)?.setBossBarShown(bossBar.bossBar, shown = false)
    }
}
