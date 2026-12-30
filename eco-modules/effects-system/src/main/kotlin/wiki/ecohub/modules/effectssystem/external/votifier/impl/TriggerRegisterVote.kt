package wiki.ecohub.modules.effectssystem.external.votifier.impl

import com.vexsoftware.votifier.model.VotifierEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `register_vote`.
 *
 * Fires when the player registers a vote through Votifier.
 */
object TriggerRegisterVote : Trigger("register_vote") {
    override val description = "Fires when the player registers a vote through Votifier."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires Votifier to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.TEXT to "The name of the voting service."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [VotifierEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: VotifierEvent) {
        val username = event.vote.username ?: return
        val player = Bukkit.getServer().getPlayerExact(username) ?: return
        val service = event.vote.serviceName ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                text = service
            )
        )
    }
}
