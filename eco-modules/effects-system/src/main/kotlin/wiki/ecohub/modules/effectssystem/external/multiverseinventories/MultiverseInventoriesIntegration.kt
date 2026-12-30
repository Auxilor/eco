package wiki.ecohub.modules.effectssystem.external.multiverseinventories

import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.mvplugins.multiverse.inventories.event.WorldChangeShareHandlingEvent
import wiki.ecohub.core.event.armor.ArmorChangeEvent
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Fires an armour change event after Multiverse-Inventories swaps a player's inventory between worlds.
 *
 * @param plugin The plugin used to schedule the check.
 */
class MultiverseInventoriesIntegration(
    private val plugin: EcoPlugin
): Listener {
    /**
     * Records the player's armour, then calls `ArmorChangeEvent` with the armour after the inventory swap.
     *
     * @param event The event.
     */
    @EventHandler
    fun onWorldChange(event: WorldChangeShareHandlingEvent) {
        val player = event.player
        val before = player.inventory.armorContents.toMutableList()
        this.plugin.scheduler.onEntity(player).run {
            val after = player.inventory.armorContents.toMutableList()
            Bukkit.getPluginManager().callEvent(ArmorChangeEvent(player, before, after))
        }
    }
}
