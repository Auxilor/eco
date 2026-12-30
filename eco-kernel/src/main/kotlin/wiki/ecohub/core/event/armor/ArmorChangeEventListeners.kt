package wiki.ecohub.core.event.armor

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockDispenseArmorEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.armorContents
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Turns [ArmorEquipEvent]s into [ArmorChangeEvent]s, holding the armor before and after.
 *
 * Several equip events from one action only fire one change event, on the next tick.
 *
 * @param plugin The plugin.
 */
class ArmorChangeEventListeners(
    private val plugin: EcoPlugin
) : Listener {
    // A single action can produce several ArmorEquipEvents, which would otherwise each
    // schedule an identical ArmorChangeEvent for the following tick.
    private val pending = ConcurrentHashMap.newKeySet<UUID>()

    /**
     * Schedule an armor change event for the player.
     *
     * @param event The event.
     */
    @EventHandler
    fun onArmorChange(event: ArmorEquipEvent) {
        val player = event.player

        if (!pending.add(player.uniqueId)) {
            return
        }

        val ecoPlayer = player
        val before = ecoPlayer.armorContents.toMutableList()
        plugin.scheduler.onEntity(ecoPlayer).run {
            pending.remove(player.uniqueId)
            val after = ecoPlayer.armorContents.toMutableList()
            val armorChangeEvent = ArmorChangeEvent(ecoPlayer, before, after)
            Bukkit.getPluginManager().callEvent(armorChangeEvent)
        }
    }

    /**
     * Fire an equip event when a dispenser puts armor on a player.
     *
     * @param event The event.
     */
    @EventHandler
    fun dispenseArmorEvent(event: BlockDispenseArmorEvent) {
        val type = ArmorType.matchType(event.item)
        val target = event.targetEntity
        if (type != null && target is Player) {
            Bukkit.getPluginManager().callEvent(ArmorEquipEvent(target))
        }
    }
}
