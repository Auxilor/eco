package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.events.ChunkDeleteEvent
import me.angeschossen.lands.api.events.land.claiming.LandUnclaimAllEvent
import me.angeschossen.lands.api.events.land.claiming.selection.LandUnclaimSelectionEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Fires when the player unclaims Lands chunks.
 *
 * Registered as the `unclaim` trigger.
 */
object TriggerUnclaim : Trigger("unclaim") {
    override val description = "Fires when the player unclaims Lands chunks."

    override val categories = setOf("world")

    override val additionalInfo = listOf("Requires Lands to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The number of chunks unclaimed."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE
    )

    private val multiChunkUnclaimingPlayers = ConcurrentHashMap<UUID, Int>()

    /**
     * Implementation notes:
     * - `this.dispatch`: TriggerDispatchEvent may only be triggered synchronously.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: LandUnclaimSelectionEvent) {
        val landPlayer = event.landPlayer ?: return
        val player = Bukkit.getServer().getPlayer(landPlayer.uid) ?: return

        if (event.affectedChunks.size > 1) {
            multiChunkUnclaimingPlayers[player.uniqueId] = event.affectedChunks.size
        }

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
    }

    /**
     * Handles `LandUnclaimAllEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: LandUnclaimAllEvent) {
        val landPlayer = event.landPlayer ?: return
        val player = Bukkit.getServer().getPlayer(landPlayer.uid) ?: return

        if (event.land.chunksAmount > 1) {
            multiChunkUnclaimingPlayers[player.uniqueId] = event.land.chunksAmount
        }

        val chunks = event.land.chunksAmount.toDouble()

        plugin.scheduler.onEntity(player).run {
            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    event = event,
                    location = player.location,
                    value = chunks
                )
            )
        }
    }

    /**
     * Implementation notes:
     * - `this.dispatch`: TriggerDispatchEvent may only be triggered synchronously.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: ChunkDeleteEvent) {
        val landPlayer = event.landPlayer ?: return
        val player = Bukkit.getServer().getPlayer(landPlayer.uid) ?: return
        val uuid = player.uniqueId

        val remaining = multiChunkUnclaimingPlayers[uuid]
        if (remaining != null) {
            if (remaining <= 1) {
                multiChunkUnclaimingPlayers.remove(uuid)
            } else {
                multiChunkUnclaimingPlayers[uuid] = remaining - 1
            }
            return
        }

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
