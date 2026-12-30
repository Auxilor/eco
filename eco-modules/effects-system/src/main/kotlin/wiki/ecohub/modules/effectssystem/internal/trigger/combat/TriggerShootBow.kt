package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityShootBowEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `shoot_bow`, which fires when the player shoots a bow or crossbow.
 */
object TriggerShootBow : Trigger("shoot_bow") {
    override val description = "Fires when the player shoots a bow or crossbow."

    override val categories = setOf("combat")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that shot the bow (same as the trigger source).",
        TriggerParameter.PROJECTILE to "The projectile that was launched.",
        TriggerParameter.VELOCITY to "The initial velocity of the launched projectile.",
        TriggerParameter.VALUE to "The draw force of the bow."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.PROJECTILE,
        TriggerParameter.VELOCITY,
        TriggerParameter.VALUE,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [EntityShootBowEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityShootBowEvent) {
        val shooter = event.entity as? LivingEntity ?: return

        this.dispatch(
            shooter.toDispatcher(),
            TriggerData(
                player = shooter as? Player,
                location = event.projectile.location,
                victim = shooter,
                projectile = event.projectile as? Projectile,
                event = event,
                velocity = event.projectile.velocity,
                value = event.charge.toDouble()
            )
        )
    }
}
