package wiki.ecohub.modules.effectssystem.internal.trigger.lifecycle

import org.bukkit.event.EventHandler
import wiki.ecohub.rules.holder.HolderEnableEvent
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `enable`, which fires when a holder is activated for the dispatcher, such as when an item is equipped.
 */
object TriggerEnable : Trigger("enable") {
    override val description = "Fires when a holder is activated for the dispatcher, such as when an item is equipped."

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
     * Dispatches this trigger from [HolderEnableEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: HolderEnableEvent) {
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
