package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import me.fergs.phantomdungeons.events.PlayerEnterZoneEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.dispatchFor
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `pd_enter_zone`.
 *
 * Fires when the player enters a PhantomDungeons zone.
 */
object TriggerPdEnterZone : Trigger("pd_enter_zone") {
    override val description = "Fires when the player enters a PhantomDungeons zone."

    override val categories = setOf("player", "movement")

    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The number of the zone's stage.",
        TriggerParameter.TEXT to "The ID of the zone."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [PlayerEnterZoneEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerEnterZoneEvent) {
        dispatchFor(event.player, event.stageNumber.toDouble(), text = event.zoneId)
    }
}
