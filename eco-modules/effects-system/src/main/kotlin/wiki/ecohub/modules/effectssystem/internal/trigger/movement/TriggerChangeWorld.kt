package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerChangedWorldEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `change_world`, which fires when the player moves to a different world.
 */
object TriggerChangeWorld : Trigger("change_world") {
    override val description = "Fires when the player moves to a different world."

    override val categories = setOf("movement", "world")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location in the destination world.",
        TriggerParameter.VELOCITY to "The player's velocity at the time of the world change.",
        TriggerParameter.ITEM to "The item in the player's main hand.",
        TriggerParameter.TEXT to "The name of the world the player moved to."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VELOCITY,
        TriggerParameter.ITEM,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [PlayerChangedWorldEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerChangedWorldEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = event.player.location,
                velocity = player.velocity,
                event = event,
                item = player.inventory.itemInMainHand,
                text = event.player.world.name
            )
        )
    }
}
