package wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl

import net.william278.husktowns.events.MemberJoinEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player joins a HuskTowns town.
 *
 * Registered as the `join_town` trigger.
 */
object TriggerJoinTown : Trigger("join_town") {
    override val description = "Fires when the player joins a HuskTowns town."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires HuskTowns to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The role name the player was assigned on joining."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.TEXT
    )

    /**
     * Handles `MemberJoinEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: MemberJoinEvent) {
        val player = event.player
        val role = event.memberRole.name ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                text = role
            )
        )
    }
}
