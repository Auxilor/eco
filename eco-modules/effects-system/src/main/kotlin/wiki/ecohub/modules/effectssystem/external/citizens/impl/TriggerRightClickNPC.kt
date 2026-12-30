package wiki.ecohub.modules.effectssystem.external.citizens.impl

import net.citizensnpcs.api.event.NPCRightClickEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `right_click_npc`.
 *
 * Fires when the player right-clicks a Citizens NPC.
 */
object TriggerRightClickNPC : Trigger("right_click_npc") {
    override val description = "Fires when the player right-clicks a Citizens NPC."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf("Requires Citizens to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT
    )

    /**
     * Dispatches this trigger from [NPCRightClickEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: NPCRightClickEvent) {
        val player = event.clicker ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event
            )
        )
    }
}
