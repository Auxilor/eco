package wiki.ecohub.modules.effectssystem.external.fancynpcs.impl

import de.oliver.fancynpcs.api.actions.ActionTrigger
import de.oliver.fancynpcs.api.events.NpcInteractEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `right_click_npc`.
 *
 * Fires when the player right-clicks a FancyNPCs NPC.
 */
object TriggerRightClickNPC : Trigger("right_click_npc") {
    override val description = "Fires when the player right-clicks a FancyNPCs NPC."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf("Requires FancyNPCs to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT
    )

    /**
     * Dispatches this trigger from [NpcInteractEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: NpcInteractEvent) {
        if (event.interactionType == ActionTrigger.RIGHT_CLICK) {
            val player = event.player

            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    event = event
                )
            )
        }
    }
}
