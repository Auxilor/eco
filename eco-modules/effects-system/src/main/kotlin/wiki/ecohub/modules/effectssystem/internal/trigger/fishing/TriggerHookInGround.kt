package wiki.ecohub.modules.effectssystem.internal.trigger.fishing

import org.bukkit.entity.Item
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerFishEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `hook_in_ground`, which fires when the player's fishing hook embeds in the ground.
 */
object TriggerHookInGround : Trigger("hook_in_ground") {
    override val description = "Fires when the player's fishing hook embeds in the ground."

    override val categories = setOf("fishing")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the fishing hook.",
        TriggerParameter.ITEM to "The item on the hook, if any."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )

    /**
     * Dispatches this trigger from [PlayerFishEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerFishEvent) {
        if (event.state != PlayerFishEvent.State.IN_GROUND) {
            return
        }

        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = event.hook.location,
                event = event,
                item = (event.caught as? Item)?.itemStack
            )
        )
    }
}
