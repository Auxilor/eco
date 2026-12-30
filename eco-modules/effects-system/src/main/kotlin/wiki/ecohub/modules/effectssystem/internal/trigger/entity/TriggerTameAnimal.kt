package wiki.ecohub.modules.effectssystem.internal.trigger.entity

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityTameEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `tame_animal`, which fires when the player tames an animal.
 */
object TriggerTameAnimal : Trigger("tame_animal") {
    override val description = "Fires when the player tames an animal."

    override val categories = setOf("interaction")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.ITEM to "The item used to tame the animal.",
        TriggerParameter.VICTIM to "The animal that was tamed."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )

    /**
     * Dispatches this trigger from [EntityTameEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityTameEvent) {
        val player = event.owner as? Player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                victim = event.entity,
                location = player.location,
                event = event
            )
        )
    }
}
