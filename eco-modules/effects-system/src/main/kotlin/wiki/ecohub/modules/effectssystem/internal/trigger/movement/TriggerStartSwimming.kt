package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityToggleSwimEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `start_swimming`, which fires when a player starts swimming.
 */
object TriggerStartSwimming : Trigger("start_swimming") {
    override val description = "Fires when a player starts swimming."

    override val categories = setOf("movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location when they started swimming."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [EntityToggleSwimEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityToggleSwimEvent) {
        if (!event.isSwimming) return
        val player = event.entity as? Player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location
            )
        )
    }
}
