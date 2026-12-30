package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val HEAD_MARGIN = 0.22

/**
 * Trigger `headshot`, which fires when the player hits an entity in the head with a projectile.
 */
object TriggerHeadshot : Trigger("headshot") {
    override val description = "Fires when the player hits an entity in the head with a projectile."

    override val categories = setOf("combat")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that was hit in the head.",
        TriggerParameter.LOCATION to "The victim's location at impact.",
        TriggerParameter.VELOCITY to "The velocity of the projectile at impact.",
        TriggerParameter.PROJECTILE to "The projectile that hit the target.",
        TriggerParameter.VALUE to "The damage dealt.",
        TriggerParameter.ALT_VALUE to "The base damage, before armour, resistance, or other modifiers."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.PROJECTILE,
        TriggerParameter.VELOCITY,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    /**
     * Dispatches this trigger from [EntityDamageByEntityEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityDamageByEntityEvent) {
        val projectile = event.damager as? Projectile ?: return
        val victim = event.entity as? LivingEntity ?: return
        val shooter = projectile.shooter as? LivingEntity ?: return

        if (projectile.location.y < victim.location.y + victim.eyeHeight - HEAD_MARGIN) {
            return
        }

        this.dispatch(
            shooter.toDispatcher(),
            TriggerData(
                player = shooter as? Player,
                victim = victim,
                location = victim.location,
                event = event,
                velocity = projectile.velocity,
                value = event.finalDamage,
                altValue = event.getDamage(EntityDamageEvent.DamageModifier.BASE),
                projectile = projectile
            )
        )
    }
}
