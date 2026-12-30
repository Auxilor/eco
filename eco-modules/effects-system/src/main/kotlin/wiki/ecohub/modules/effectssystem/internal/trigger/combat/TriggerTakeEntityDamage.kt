package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.modules.effectssystem.external.mythicmobs.isMythicMob
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.entity.tryAsLivingEntity
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `take_entity_damage`, which fires when a player or entity takes damage from another entity.
 */
object TriggerTakeEntityDamage : Trigger("take_entity_damage") {
    override val description = "Fires when a player or entity takes damage from another entity."

    override val categories = setOf("combat")

    override val additionalInfo = listOf(
        "Does not fire when the attacker is a MythicMobs mob — use 'take_mythic_damage' instead."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that dealt the damage (the attacker).",
        TriggerParameter.LOCATION to "The attacker's location.",
        TriggerParameter.VALUE to "The damage taken.",
        TriggerParameter.ALT_VALUE to "The base damage, before armour, resistance, or other modifiers."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    /**
     * Implementation notes:
     * - `if (attacker.isMythicMob()) return`: If attacker is MythicMob, then skip, use 'take_mythic_damage' instead.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityDamageByEntityEvent) {
        if (event.cause == EntityDamageEvent.DamageCause.THORNS) return
        val attacker = event.damager.tryAsLivingEntity() ?: return
        val victim = event.entity
        if (attacker.isMythicMob()) return
        this.dispatch(
            victim.toDispatcher(),
            TriggerData(
                player = victim as? Player,
                victim = attacker,
                location = attacker.location,
                event = event,
                value = event.finalDamage,
                altValue = event.getDamage(EntityDamageEvent.DamageModifier.BASE)
            )
        )
    }
}
