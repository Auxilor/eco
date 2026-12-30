package wiki.ecohub.modules.effectssystem.external.paper.impl

import com.destroystokyo.paper.event.player.PlayerElytraBoostEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `elytra_boost`.
 *
 * Fires when the player boosts their elytra with a firework rocket.
 */
object TriggerElytraBoost : Trigger("elytra_boost") {
    override val description = "Fires when the player boosts their elytra with a firework rocket."

    override val categories = setOf("movement")

    override val additionalInfo = listOf("Requires Paper to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [PlayerElytraBoostEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerElytraBoostEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location
            )
        )
    }
}
