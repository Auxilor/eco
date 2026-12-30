package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerBucketEmptyEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `empty_bucket`, which fires when the player empties a bucket.
 */
object TriggerEmptyBucket : Trigger("empty_bucket") {
    override val description = "Fires when the player empties a bucket."

    override val categories = setOf("interaction")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT
    )

    /**
     * Dispatches this trigger from [PlayerBucketEmptyEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerBucketEmptyEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event
            )
        )
    }
}
