package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.events.player.area.PlayerAreaEnterEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player enters a Lands claim area.
 *
 * Registered as the `enter_claim` trigger.
 */
object TriggerEnterClaim : Trigger("enter_claim") {
    override val description = "Fires when the player enters a Lands claim area."

    override val categories = setOf("movement")

    override val additionalInfo = listOf("Requires Lands to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The name of the land area entered."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Implementation notes:
     * - `this.dispatch`: TriggerDispatchEvent may only be triggered synchronously.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerAreaEnterEvent) {
        val landPlayer = event.landPlayer ?: return
        val player = Bukkit.getServer().getPlayer(landPlayer.uid) ?: return
        val location = player.location

        plugin.scheduler.onEntity(player).run {
            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    event = event,
                    location = location,
                    text = event.area.name
                )
            )
        }
    }
}
