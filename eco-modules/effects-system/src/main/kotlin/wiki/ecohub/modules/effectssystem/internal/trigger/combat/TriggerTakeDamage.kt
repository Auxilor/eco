package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import org.bukkit.entity.LivingEntity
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
 * Trigger `take_damage`, which fires when a player or entity takes environmental damage.
 */
object TriggerTakeDamage : Trigger("take_damage") {
    override val description = "Fires when a player or entity takes environmental damage."

    override val categories = setOf("combat")

    override val additionalInfo = listOf(
        "Does not fire for damage dealt by another entity — use 'take_entity_damage' for that.",
        "Does not fire for void, /kill, or suicide damage."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that took the damage.",
        TriggerParameter.VALUE to "The final damage taken.",
        TriggerParameter.ALT_VALUE to "The base damage, before armour, resistance, or other modifiers."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    private val ignoredCauses = setOf(
        EntityDamageEvent.DamageCause.VOID,
        EntityDamageEvent.DamageCause.SUICIDE,
        EntityDamageEvent.DamageCause.KILL
    )

    /**
     * Implementation notes:
     * - `if (event is EntityDamageByEntityEvent && event.damager.tryAsLivingEnt...`: If Damager (or Projectile Shooter) is MythicMob, then skip. Use 'take_mythic_damage' instead.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityDamageEvent) {
        if (event.cause in ignoredCauses) return
        if (event is EntityDamageByEntityEvent && event.damager.tryAsLivingEntity()?.isMythicMob() == true) return
        if (event is EntityDamageByEntityEvent) return

        val victim = event.entity
        this.dispatch(
            victim.toDispatcher(),
            TriggerData(
                player = victim as? Player,
                victim = victim as? LivingEntity,
                event = event,
                value = event.finalDamage,
                altValue = event.getDamage(EntityDamageEvent.DamageModifier.BASE)
            )
        )
    }
}
