package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.FoodLevelChangeEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `lose_hunger`, which fires when the player's food level decreases.
 */
object TriggerLoseHunger : Trigger("lose_hunger") {
    override val description = "Fires when the player's food level decreases."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The amount of food level lost."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [FoodLevelChangeEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: FoodLevelChangeEvent) {
        val player = event.entity as? Player ?: return

        if (event.foodLevel > player.foodLevel) {
            return
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                value = player.foodLevel.toDouble() - event.foodLevel
            )
        )
    }
}
