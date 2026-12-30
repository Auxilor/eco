package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `fall_damage`, which fires when an entity takes fall damage.
 */
object TriggerFallDamage : Trigger("fall_damage") {
    override val description = "Fires when an entity takes fall damage."

    override val categories = setOf("combat", "movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that took fall damage.",
        TriggerParameter.LOCATION to "The entity's location.",
        TriggerParameter.VALUE to "The fall damage taken."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [EntityDamageEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityDamageEvent) {
        if (event.cause != EntityDamageEvent.DamageCause.FALL) {
            return
        }

        val victim = event.entity as? LivingEntity ?: return

        this.dispatch(
            victim.toDispatcher(),
            TriggerData(
                player = victim as? Player,
                victim = victim,
                location = victim.location,
                event = event,
                value = event.finalDamage
            )
        )
    }
}
