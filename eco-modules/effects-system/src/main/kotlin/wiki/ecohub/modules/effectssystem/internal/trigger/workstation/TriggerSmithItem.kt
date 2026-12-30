package wiki.ecohub.modules.effectssystem.internal.trigger.workstation

import wiki.ecohub.rules.RequiresModule
import org.bukkit.event.EventHandler
import org.bukkit.event.inventory.SmithItemEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.modules.menus.helper.player

/**
 * Trigger `smith_item`, which fires when the player smiths an item at a smithing table.
 *
 * Only loaded when the `menus` module is present.
 */
@RequiresModule("menus")
object TriggerSmithItem : Trigger("smith_item") {
    override val description = "Fires when the player smiths an item at a smithing table."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.ITEM to "The resulting item from the smithing table."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )

    /**
     * Dispatches this trigger from [SmithItemEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: SmithItemEvent) {
        val player = event.player
        val item = event.inventory.result

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                item = item
            )
        )
    }
}
