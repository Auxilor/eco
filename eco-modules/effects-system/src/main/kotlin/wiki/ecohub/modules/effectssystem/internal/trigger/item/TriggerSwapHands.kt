package wiki.ecohub.modules.effectssystem.internal.trigger.item

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerSwapHandItemsEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `swap_hands`, which fires when the player swaps items between main hand and off-hand.
 */
object TriggerSwapHands : Trigger("swap_hands") {
    override val description = "Fires when the player swaps items between main hand and off-hand."

    override val categories = setOf("interaction")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.ITEM to "The item now in the main hand after the swap."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )

    /**
     * Dispatches this trigger from [PlayerSwapHandItemsEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerSwapHandItemsEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event,
                item = event.mainHandItem
            ),
        )
    }
}
