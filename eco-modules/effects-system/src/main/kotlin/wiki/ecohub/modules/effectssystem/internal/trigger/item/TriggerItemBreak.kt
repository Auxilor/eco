package wiki.ecohub.modules.effectssystem.internal.trigger.item

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerItemBreakEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `item_break`, which fires when the player's item breaks from durability loss.
 */
object TriggerItemBreak : Trigger("item_break") {
    override val description = "Fires when the player's item breaks from durability loss."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.ITEM to "The item that broke."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )

    /**
     * Dispatches this trigger from [PlayerItemBreakEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerItemBreakEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                item = event.brokenItem
            )
        )
    }
}
