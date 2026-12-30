package wiki.ecohub.game.entity

import org.bukkit.entity.Arrow
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.ProjectileLaunchEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.isEcoEmpty

/**
 * Records the item an arrow was shot from as `shot-from` metadata on the arrow.
 *
 * @param plugin The plugin that owns the metadata.
 */
class ArrowDataListener(
    private val plugin: EcoPlugin
) : Listener {

    /**
     * Store the shooter's main hand item on a launched arrow.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun onLaunch(event: ProjectileLaunchEvent) {
        val arrow = event.entity

        if (arrow !is Arrow) {
            return
        }

        val entity = arrow.shooter as? LivingEntity ?: return

        val item = entity.getEquippedItem(EquipmentSlot.HAND)

        if (item.isEcoEmpty || item == null) {
            return
        }

        arrow.setMetadata("shot-from", this.plugin.createMetadataValue(item))
    }
}
