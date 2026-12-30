package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityMountEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val CUSHION = "CUSHION"

/**
 * Trigger `sit_on_cushion`, which fires when the player sits on a cushion.
 */
object TriggerSitOnCushion : Trigger("sit_on_cushion") {
    override val description = "Fires when the player sits on a cushion."
    override val categories = setOf("movement")
    override val additionalInfo = listOf("Requires 26.3 or newer.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the cushion."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT
    )

    /**
     * Dispatches this trigger when a player mounts a cushion.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityMountEvent) {
        val player = event.entity as? Player ?: return

        if (event.mount.type.name != CUSHION) {
            return
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = event.mount.location,
                event = event
            )
        )
    }
}
