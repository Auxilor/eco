package wiki.ecohub.modules.effectssystem.external.paper.impl

import com.destroystokyo.paper.event.block.BeaconEffectEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `beacon_effect`.
 *
 * Fires when the player receives a potion effect from a beacon.
 */
object TriggerBeaconEffect : Trigger("beacon_effect") {
    override val description = "Fires when the player receives a potion effect from a beacon."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires Paper to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [BeaconEffectEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: BeaconEffectEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event
            )
        )
    }
}
