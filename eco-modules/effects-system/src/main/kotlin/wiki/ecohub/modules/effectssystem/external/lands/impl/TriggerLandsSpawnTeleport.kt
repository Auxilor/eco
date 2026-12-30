package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.events.land.spawn.LandSpawnTeleportEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player teleports to a Lands land spawn point.
 *
 * Registered as the `lands_spawn_teleport` trigger.
 */
object TriggerLandsSpawnTeleport : Trigger("lands_spawn_teleport") {
    override val description = "Fires when the player teleports to a Lands land spawn point."

    override val categories = setOf("movement")

    override val additionalInfo = listOf("Requires Lands to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The name of the land."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Handles `LandSpawnTeleportEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: LandSpawnTeleportEvent) {
        val landPlayer = event.landPlayer
        val player = Bukkit.getServer().getPlayer(landPlayer.uid) ?: return
        val location = player.location

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                location = location,
                text = event.land.name
            )
        )
    }
}
