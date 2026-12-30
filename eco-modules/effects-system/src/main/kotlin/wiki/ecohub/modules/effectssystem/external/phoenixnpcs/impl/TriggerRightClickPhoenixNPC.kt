package wiki.ecohub.modules.effectssystem.external.phoenixnpcs.impl

import com.phoenixplugins.phoenixnpcs.api.ClickType
import com.phoenixplugins.phoenixnpcs.api.events.NpcInteractEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `right_click_phoenix_npc`.
 *
 * Fires when the player right-clicks a PhoenixNPCs NPC.
 */
object TriggerRightClickPhoenixNPC : Trigger("right_click_phoenix_npc") {
    override val description = "Fires when the player right-clicks a PhoenixNPCs NPC."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf("Requires PhoenixNPCs to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT
    )

    /**
     * Dispatches this trigger from [NpcInteractEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: NpcInteractEvent) {
        if (event.click != ClickType.RIGHT) {
            return
        }

        this.dispatch(
            event.player.toDispatcher(),
            TriggerData(
                player = event.player,
                location = event.npc.currentLocation,
                event = event
            )
        )
    }
}
