package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.event.EventHandler
import org.bukkit.event.raid.RaidFinishEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `win_raid`, which fires when the player wins a raid.
 */
object TriggerWinRaid : Trigger("win_raid") {
    override val description = "Fires when the player wins a raid."

    override val categories = setOf("combat", "world")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the raid.",
        TriggerParameter.VALUE to "The bad omen level of the raid, plus one."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [RaidFinishEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: RaidFinishEvent) {
        for (player in event.winners) {
            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    location = event.raid.location,
                    value = event.raid.badOmenLevel.toDouble() + 1
                )
            )
        }
    }
}
