package wiki.ecohub.modules.effectssystem.internal.trigger.lifecycle

import org.bukkit.event.EventHandler
import wiki.ecohub.rules.holder.HolderDisableEvent
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `disable`, which fires when a holder is deactivated for the dispatcher, such as when an item is unequipped.
 */
object TriggerDisable : Trigger("disable") {
    override val description = "Fires when a holder is deactivated for the dispatcher, such as when an item is unequipped."

    override val categories = setOf("meta")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The dispatcher as a living entity, if applicable."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT
    )

    /**
     * Dispatches this trigger from [HolderDisableEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: HolderDisableEvent) {
        val dispatcher = event.dispatcher

        this.dispatch(
            dispatcher,
            TriggerData(
                player = dispatcher.get(),
                victim = dispatcher.get(),
                event = event
            ),
            forceHolders = listOf(event.holder)
        )
    }
}
