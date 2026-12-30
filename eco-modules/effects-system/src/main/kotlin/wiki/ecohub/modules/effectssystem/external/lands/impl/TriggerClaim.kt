package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.events.ChunkPostClaimEvent
import me.angeschossen.lands.api.events.land.claiming.selection.LandClaimSelectionEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player claims land chunks in Lands.
 *
 * Registered as the `claim` trigger.
 */
object TriggerClaim : Trigger("claim") {
    override val description = "Fires when the player claims land chunks in Lands."

    override val categories = setOf("world")

    override val additionalInfo = listOf("Requires Lands to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The number of chunks claimed."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE
    )

    /**
     * Handles `LandClaimSelectionEvent` and dispatches this trigger on the thread of the player, as Lands
     * can fire the event from another one.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handleClaimSelection(event: LandClaimSelectionEvent) {
        if (event.affectedChunks.size > 1.0) {
            val landPlayer = event.landPlayer ?: return
            val player = Bukkit.getServer().getPlayer(landPlayer.uid) ?: return

            plugin.scheduler.onEntity(player).run {
                this.dispatch(
                    player.toDispatcher(),
                    TriggerData(
                        player = player,
                        event = event,
                        location = player.location,
                        value = event.affectedChunks.size.toDouble()
                    )
                )
            }
            return
        }
    }

    /**
     * Handles `ChunkPostClaimEvent` and dispatches this trigger on the thread of the player, as Lands
     * can fire the event from another one.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handlePostClaim(event: ChunkPostClaimEvent) {
        val landPlayer = event.landPlayer ?: return
        val player = Bukkit.getServer().getPlayer(landPlayer.uid) ?: return

        plugin.scheduler.onEntity(player).run {
            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    event = event,
                    location = player.location
                )
            )
        }
    }
}
