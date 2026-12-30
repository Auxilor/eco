package wiki.ecohub.rules.trigger

import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher

/**
 * The `leave` trigger, dispatched when a player quits, before their effects are disabled.
 */
object TriggerLeave : Trigger("leave") {
    override val description = "Fires when the player leaves the server."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location on leaving."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatched by the quit cleanup before the player's effects are disabled.
     */
    internal fun dispatchLeave(player: Player) {
        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location
            )
        )
    }
}
