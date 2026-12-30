package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityResurrectEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `resurrect`, which fires when the player is resurrected by a totem of undying.
 */
object TriggerResurrect : Trigger("resurrect") {
    override val description = "Fires when the player is resurrected by a totem of undying."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [EntityResurrectEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityResurrectEvent) {
        val player = event.entity as? Player ?: return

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
