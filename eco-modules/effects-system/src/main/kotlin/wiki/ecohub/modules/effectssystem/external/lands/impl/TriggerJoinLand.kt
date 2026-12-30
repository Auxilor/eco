package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.events.LandTrustPlayerEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player is trusted into a Lands land by another player.
 *
 * Registered as the `join_land` trigger.
 */
object TriggerJoinLand : Trigger("join_land") {
    override val description = "Fires when the player is trusted into a Lands land by another player."

    override val categories = setOf("player")

    override val additionalInfo = listOf("Requires Lands to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The land owner who performed the trust action.",
        TriggerParameter.LOCATION to "The trusted player's location.",
        TriggerParameter.TEXT to "The name of the land."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Handles `LandTrustPlayerEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: LandTrustPlayerEvent) {
        val trustedPlayer = event.targetUUID
        val player = Bukkit.getServer().getPlayer(trustedPlayer) ?: return
        val trustingPlayer = event.landPlayer ?: return
        val trustee = Bukkit.getServer().getPlayer(trustingPlayer.uid) ?: return
        val location = player.location

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                location = location,
                victim = trustee,
                text = event.land.name
            )
        )
    }
}
