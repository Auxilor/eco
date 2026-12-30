package wiki.ecohub.modules.effectssystem.internal.trigger.lifecycle

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerJoinEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.holders
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `join`, which fires when the player joins the server.
 */
object TriggerJoin : Trigger("join") {
    override val description = "Fires when the player joins the server."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location on joining."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [PlayerJoinEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerJoinEvent) {
        val dispatcher = event.player.toDispatcher()

        this.dispatch(
            dispatcher,
            TriggerData(
                player = event.player,
                location = event.player.location
            ),
            forceHolders = dispatcher.holders
        )
    }
}
