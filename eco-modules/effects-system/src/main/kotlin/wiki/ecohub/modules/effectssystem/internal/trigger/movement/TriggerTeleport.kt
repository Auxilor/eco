package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerTeleportEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `teleport`, which fires when the player teleports.
 */
object TriggerTeleport : Trigger("teleport") {
    override val description = "Fires when the player teleports."

    override val categories = setOf("movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The destination location.",
        TriggerParameter.TEXT to "The cause of the teleport."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT,
        TriggerParameter.EVENT
    )

    /**
     * Dispatches this trigger from [PlayerTeleportEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerTeleportEvent) {
        plugin.scheduler.onEntity(event.player).run {
            this.dispatch(
                event.player.toDispatcher(),
                TriggerData(
                    player = event.player,
                    event = event,
                    location = event.to,
                    text = event.cause.name.lowercase()
                )
            )
        }
    }
}
