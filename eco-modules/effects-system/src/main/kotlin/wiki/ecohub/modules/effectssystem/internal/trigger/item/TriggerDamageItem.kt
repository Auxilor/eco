package wiki.ecohub.modules.effectssystem.internal.trigger.item

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerItemDamageEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `damage_item`, which fires when the player's held item takes durability damage.
 */
object TriggerDamageItem : Trigger("damage_item") {
    override val description = "Fires when the player's held item takes durability damage."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.ITEM to "The item that was damaged.",
        TriggerParameter.VALUE to "The amount of durability damage applied."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [PlayerItemDamageEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerItemDamageEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                item = event.item,
                value = event.damage.toDouble(),
                event = event
            )
        )
    }
}
