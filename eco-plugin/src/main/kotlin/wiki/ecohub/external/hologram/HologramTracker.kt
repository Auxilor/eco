package wiki.ecohub.external.hologram

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerChangedWorldEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.player.PlayerRespawnEvent
import org.bukkit.event.player.PlayerTeleportEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private const val REFRESH_INTERVAL = 20L

/**
 * Spawns and despawns holograms for each player based on visibility and view distance.
 *
 * Each online player is checked every second.
 *
 * @param plugin The plugin.
 */
class HologramTracker(
    private val plugin: EcoPlugin
) : Listener {
    private val holograms: MutableSet<EcoHologram> = ConcurrentHashMap.newKeySet()

    // Per-player: hologram entity ids currently sent to that player.
    private val sent: MutableMap<UUID, MutableSet<Int>> = ConcurrentHashMap()

    // Per-player: the recurring reconcile task running on that player's entity scheduler.
    private val refreshTasks = ConcurrentHashMap<UUID, EcoTask>()

    /**
     * Start tracking a hologram and show it to online players who should see it.
     *
     * @param hologram The hologram.
     */
    fun register(hologram: EcoHologram) {
        holograms.add(hologram)
        for (player in Bukkit.getServer().onlinePlayers) {
            reconcile(player, hologram)
        }
    }

    /**
     * Stop tracking a hologram and despawn it for every player it was sent to.
     *
     * @param hologram The hologram.
     */
    fun unregister(hologram: EcoHologram) {
        holograms.remove(hologram)
        val id = hologram.handle.entityId
        for (player in Bukkit.getServer().onlinePlayers) {
            if (sent[player.uniqueId]?.remove(id) == true) {
                hologram.handle.despawn(player)
            }
        }
    }

    /**
     * Send a hologram's current lines to every player it was sent to.
     *
     * @param hologram The hologram.
     */
    fun pushContents(hologram: EcoHologram) {
        val id = hologram.handle.entityId
        for (player in Bukkit.getServer().onlinePlayers) {
            if (sent[player.uniqueId]?.contains(id) == true) {
                hologram.handle.updateData(player, hologram.currentContents())
            }
        }
    }

    /**
     * Implementation notes:
     * - `}`: Players who now enter/leave range are handled by the next reconcile tick.
     */
    fun pushLocation(hologram: EcoHologram) {
        val id = hologram.handle.entityId
        for (player in Bukkit.getServer().onlinePlayers) {
            if (sent[player.uniqueId]?.contains(id) == true) {
                hologram.handle.updateLocation(player, hologram.getLocation())
            }
        }
    }

    /**
     * Spawn or despawn every hologram for a player as needed.
     *
     * @param player The player.
     */
    fun refreshFor(player: Player) {
        for (hologram in holograms) {
            reconcile(player, hologram)
        }
    }

    /**
     * Bring a single player's view of a single hologram in line with what it should be.
     *
     * Implementation notes:
     * - `hologram.handle.spawn(player)`: spawn() already sends a metadata packet built from the entity's current
     *   (already up to date) entityData, so a follow-up updateData() here would
     *   just resend the same contents a second time.
     */
    private fun reconcile(player: Player, hologram: EcoHologram) {
        val id = hologram.handle.entityId
        val playerSent = sent.computeIfAbsent(player.uniqueId) { ConcurrentHashMap.newKeySet() }
        val should = shouldShow(player, hologram)
        val currentlySent = playerSent.contains(id)

        if (should && !currentlySent) {
            hologram.handle.spawn(player)
            playerSent.add(id)
        } else if (!should && currentlySent) {
            hologram.handle.despawn(player)
            playerSent.remove(id)
        }
    }

    private fun shouldShow(player: Player, hologram: EcoHologram): Boolean {
        if (!hologram.shouldSee(player)) return false
        val loc = hologram.getLocation()
        val world = loc.world ?: return false
        if (player.world != world) return false
        val range = player.clientViewDistance.coerceAtMost(Bukkit.getServer().viewDistance) * 16.0
        return player.location.distanceSquared(loc) <= range * range
    }

    /**
     * Register the listener and start refreshing for online players.
     */
    fun start() {
        plugin.eventManager.registerListener(this)

        createTasks()
    }

    /**
     * Start refreshing for every online player. Called again after each reload that cancels
     * tasks, as that stops the refresh tasks of players already online.
     */
    fun createTasks() {
        for (player in Bukkit.getServer().onlinePlayers) {
            startRefreshing(player)
        }
    }

    // Implementation notes:
    // - `refreshTasks[player.uniqueId] = plugin.scheduler.onEntity(player)`: Reconcile every second; cheap relative to network, robust to teleports/mounts.
    private fun startRefreshing(player: Player) {
        val existing = refreshTasks.remove(player.uniqueId)
        existing?.cancel()

        refreshTasks[player.uniqueId] = plugin.scheduler.onEntity(player)
            .onRetired { refreshTasks.remove(player.uniqueId) }
            .runTimer(Runnable { refreshFor(player) }, REFRESH_INTERVAL, REFRESH_INTERVAL)
    }

    /**
     * Stop refreshing and despawn every hologram for every player.
     */
    fun shutdown() {
        for (task in refreshTasks.values) {
            task.cancel()
        }
        refreshTasks.clear()

        for (hologram in holograms) {
            val id = hologram.handle.entityId
            for (player in Bukkit.getServer().onlinePlayers) {
                if (sent[player.uniqueId]?.remove(id) == true) {
                    hologram.handle.despawn(player)
                }
            }
        }
        holograms.clear()
        sent.clear()
    }

    /**
     * Show holograms to a joining player and start refreshing for them.
     *
     * @param event The event.
     */
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        refreshFor(event.player)
        startRefreshing(event.player)
    }

    /**
     * Forget a quitting player and stop refreshing for them.
     *
     * @param event The event.
     */
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        sent.remove(event.player.uniqueId)
        refreshTasks.remove(event.player.uniqueId)?.cancel()
    }

    /**
     * Refresh holograms for a player who changed world.
     *
     * @param event The event.
     */
    @EventHandler
    fun onWorld(event: PlayerChangedWorldEvent) {
        refreshFor(event.player)
    }

    /**
     * Implementation notes:
     * - `val player = event.player`: Don't just drop the record and assume the client discarded the entities: if a
     *   hologram is unregister()'d in the window between this wipe and the next reconcile
     *   tick, unregister() checks `sent` to decide whether to send a despawn packet, finds
     *   nothing there, and skips it - stranding the entity on the client until relog. Send
     *   the despawn ourselves so removal is never contingent on that race.
     */
    @EventHandler
    fun onRespawn(event: PlayerRespawnEvent) {
        val player = event.player
        val ids = sent.remove(player.uniqueId) ?: return
        for (hologram in holograms) {
            if (hologram.handle.entityId in ids) {
                hologram.handle.despawn(player)
            }
        }
    }

    /**
     * Refresh holograms for a player who teleported.
     *
     * @param event The event.
     */
    @EventHandler
    fun onTeleport(event: PlayerTeleportEvent) {
        refreshFor(event.player)
    }
}
