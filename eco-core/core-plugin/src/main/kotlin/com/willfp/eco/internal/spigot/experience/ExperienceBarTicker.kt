package com.willfp.eco.internal.spigot.experience

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.scheduling.EcoTask
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent

private val levelCostMenus = setOf(InventoryType.ENCHANTING, InventoryType.ANVIL)

/**
 * Updates each online player's experience bar on the player's own thread, and shows real
 * experience while a menu that costs levels is open.
 */
class ExperienceBarTicker(
    private val plugin: EcoPlugin,
    private val service: ExperienceBarService
) : Listener {
    private val tasks = ConcurrentHashMap<UUID, EcoTask>()

    fun startAll() {
        for (player in Bukkit.getOnlinePlayers()) {
            start(player)
        }
    }

    private fun start(player: Player) {
        tasks.put(
            player.uniqueId,
            plugin.scheduler.on(player).runTimer(
                ExperienceBarService.TICK_INTERVAL,
                ExperienceBarService.TICK_INTERVAL
            ) { service.setSuspended(player, player.openInventory.type in levelCostMenus) }
        )?.cancel()
    }

    /**
     * The first experience packet is sent after this event, so updating here stops real experience
     * from flashing.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onJoin(event: PlayerJoinEvent) {
        start(event.player)
        service.update(event.player)
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        tasks.remove(event.player.uniqueId)?.cancel()
        service.remove(event.player)
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onOpen(event: InventoryOpenEvent) {
        val player = event.player as? Player ?: return

        if (event.view.type in levelCostMenus) {
            service.setSuspended(player, true)
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onClose(event: InventoryCloseEvent) {
        val player = event.player as? Player ?: return

        if (event.view.type !in levelCostMenus) {
            return
        }

        plugin.scheduler.on(player).run {
            if (player.isOnline && player.openInventory.type !in levelCostMenus) {
                service.setSuspended(player, false)
            }
        }
    }
}
