package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.event.EventHandler
import wiki.ecohub.core.event.DropQueuePushEvent
import wiki.ecohub.core.event.NaturalExpGainEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Trigger `gain_xp`, which fires when the player gains experience points.
 */
object TriggerGainXp : Trigger("gain_xp") {
    override val description = "Fires when the player gains experience points."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The amount of experience gained."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    private val telekinesisGranted = ConcurrentHashMap.newKeySet<UUID>()

    /**
     * Dispatches this trigger for experience gained naturally, unless telekinesis already
     * dispatched it this tick.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: NaturalExpGainEvent) {
        val player = event.expChangeEvent.player

        if (player.uniqueId in telekinesisGranted) {
            return
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event.expChangeEvent,
                value = event.expChangeEvent.amount.toDouble()
            )
        )
    }

    /**
     * Dispatches this trigger for experience given by telekinesis, and marks the player so the
     * natural gain that follows in the same tick is not counted twice.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: DropQueuePushEvent) {
        if (!event.isTelekinetic) return
        if (event.xp <= 0) return

        val player = event.player

        telekinesisGranted += player.uniqueId
        plugin.scheduler.global().run {
            telekinesisGranted -= player.uniqueId
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                value = event.xp.toDouble()
            )
        )
    }
}
