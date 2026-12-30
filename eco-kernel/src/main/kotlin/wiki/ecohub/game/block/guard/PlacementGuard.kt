package wiki.ecohub.game.block.guard

import org.bukkit.Bukkit
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Stop players placing this plugin's items that are only blocks by their base material, such as
 * keys, scrolls or talismans on a player head. The guard is a listener of this plugin, so it stops
 * when the plugin disables.
 *
 * @param priority When the placement is cancelled relative to other plugins.
 * @param isUnplaceable If the item in hand must not be placed.
 */
fun EcoPlugin.preventPlacing(
    priority: EventPriority = EventPriority.NORMAL,
    isUnplaceable: (ItemStack) -> Boolean
) {
    Bukkit.getPluginManager().registerEvent(
        BlockPlaceEvent::class.java,
        PlacementGuardListener,
        priority,
        { _, event ->
            if (event is BlockPlaceEvent && isUnplaceable(event.itemInHand)) {
                event.isCancelled = true
                event.setBuild(false)
            }
        },
        this
    )
}

private object PlacementGuardListener : Listener
