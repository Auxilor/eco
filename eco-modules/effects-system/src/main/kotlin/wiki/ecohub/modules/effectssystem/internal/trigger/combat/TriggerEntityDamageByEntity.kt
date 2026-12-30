package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `entity_damage_by_entity`, which fires when an entity is damaged by another entity.
 */
object TriggerEntityDamageByEntity : Trigger("entity_damage_by_entity") {
    override val description = "Fires when an entity is damaged by another entity."

    override val categories = setOf("entity")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that dealt the damage (the attacker).",
        TriggerParameter.LOCATION to "The location of the damaged entity.",
        TriggerParameter.VALUE to "The damage dealt.",
        TriggerParameter.ALT_VALUE to "The base damage, before armour, resistance, or other modifiers."
    )

    override val parameters = setOf(
        TriggerParameter.VICTIM,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    /**
     * Dispatches this trigger from [EntityDamageByEntityEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: EntityDamageByEntityEvent) {
        val entity = event.entity
        val damager = event.damager as? LivingEntity ?: return

        this.dispatch(
            entity.toDispatcher(),
            TriggerData(
                victim = damager,
                location = entity.location,
                value = event.finalDamage,
                altValue = event.getDamage(EntityDamageEvent.DamageModifier.BASE)
            ).apply { damageEvent = event }
        )
    }
}
