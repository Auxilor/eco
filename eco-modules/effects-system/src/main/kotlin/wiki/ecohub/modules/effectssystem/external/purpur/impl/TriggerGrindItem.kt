package wiki.ecohub.modules.effectssystem.external.purpur.impl

import org.bukkit.event.EventHandler
import org.purpurmc.purpur.event.inventory.GrindstoneTakeResultEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `grind_item`.
 *
 * Fires when the player takes a result from a grindstone.
 */
object TriggerGrindItem : Trigger("grind_item") {
    override val description = "Fires when the player takes a result from a grindstone."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf("Requires Purpur to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The resulting item after grinding.",
        TriggerParameter.VALUE to "The experience released by the grindstone."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [GrindstoneTakeResultEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: GrindstoneTakeResultEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                item = event.result,
                value = event.experienceAmount.toDouble()
            )
        )
    }
}
