package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityToggleGlideEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `deploy_elytra`, which fires when an entity toggles elytra gliding.
 */
object TriggerDeployElytra : Trigger("deploy_elytra") {
    override val description = "Fires when an entity toggles elytra gliding."

    override val categories = setOf("movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that toggled elytra gliding.",
        TriggerParameter.LOCATION to "The entity's location."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [EntityToggleGlideEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityToggleGlideEvent) {
        val entity = event.entity as? LivingEntity ?: return

        this.dispatch(
            entity.toDispatcher(),
            TriggerData(
                player = entity as? Player,
                victim = entity,
                location = entity.location,
                event = event
            )
        )
    }
}
