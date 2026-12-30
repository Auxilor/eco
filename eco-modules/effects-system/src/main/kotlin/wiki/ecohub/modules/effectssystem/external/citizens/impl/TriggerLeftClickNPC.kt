package wiki.ecohub.modules.effectssystem.external.citizens.impl

import net.citizensnpcs.api.event.NPCLeftClickEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `left_click_npc`.
 *
 * Fires when the player left-clicks a Citizens NPC.
 */
object TriggerLeftClickNPC : Trigger("left_click_npc") {
    override val description = "Fires when the player left-clicks a Citizens NPC."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf("Requires Citizens to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT
    )

    /**
     * Dispatches this trigger from [NPCLeftClickEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: NPCLeftClickEvent) {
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
