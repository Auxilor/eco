package wiki.ecohub.modules.effectssystem.internal.progression

import wiki.ecohub.modules.progression.item.ItemLevelUpEvent
import wiki.ecohub.rules.RequiresModule
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when an item levels up.
 *
 * Registered as the `level_up_item` trigger.
 */
@RequiresModule("progression")
object TriggerLevelUpItem : Trigger("level_up_item") {
    override val description = "Fires when an item levels up."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The item that levelled up.",
        TriggerParameter.TEXT to "The ID of the item that was levelled up.",
        TriggerParameter.VALUE to "The new level of the item."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.ITEM,
        TriggerParameter.TEXT,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger when an item levels up.
     *
     * Sends the player, the item, the new level as the value and the level type ID as the text.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: ItemLevelUpEvent) {
        this.dispatch(
            event.player.toDispatcher(),
            TriggerData(
                player = event.player,
                item = event.item,
                value = event.level.toDouble(),
                text = event.type.id
            )
        )
    }
}
