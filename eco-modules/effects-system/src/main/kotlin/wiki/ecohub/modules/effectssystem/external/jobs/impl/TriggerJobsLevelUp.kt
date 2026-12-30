package wiki.ecohub.modules.effectssystem.external.jobs.impl

import com.gamingmesh.jobs.api.JobsLevelUpEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `jobs_level_up`.
 *
 * Fires when the player gains a level in a Jobs Reborn job.
 */
object TriggerJobsLevelUp : Trigger("jobs_level_up") {
    override val description = "Fires when the player gains a level in a Jobs Reborn job."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires Jobs Reborn to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The new job level."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [JobsLevelUpEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: JobsLevelUpEvent) {
        val player = event.player.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                value = event.level.toDouble()
            )
        )
    }
}
