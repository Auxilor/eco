package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.Trident
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.ProjectileLaunchEvent
import wiki.ecohub.core.platform.getPluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.holders
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val META_KEY = "libreforge_trident_holders"

/**
 * Trigger `trident_attack`, which fires when the player's thrown trident hits an entity.
 */
object TriggerTridentAttack : Trigger("trident_attack") {
    override val description = "Fires when the player's thrown trident hits an entity."

    override val categories = setOf("combat")

    override val additionalInfo = listOf("Requires Paper to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that was hit by the trident.",
        TriggerParameter.LOCATION to "The trident's location at impact.",
        TriggerParameter.PROJECTILE to "The trident projectile.",
        TriggerParameter.ITEM to "The trident item stack.",
        TriggerParameter.VELOCITY to "The trident's velocity at impact.",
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
        TriggerParameter.ITEM,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    /**
     * Records the holders of the living entity that threw a trident on the trident itself, so
     * its hit uses the effects the thrower had when it was thrown.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun onProjectileLaunch(event: ProjectileLaunchEvent) {
        val shooter = event.entity.shooter as? LivingEntity ?: return
        val trident = event.entity as? Trident ?: return

        trident.setPluginMetadata(
            META_KEY,
            shooter.toDispatcher().holders
        )
    }

    /**
     * Dispatches this trigger when a thrown trident damages a living entity, using the
     * holders recorded at launch when there are any.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityDamageByEntityEvent) {
        val trident = event.damager as? Trident ?: return
        val victim = event.entity as? LivingEntity ?: return

        val shooter = trident.shooter as? LivingEntity ?: return

        @Suppress("UNCHECKED_CAST")
        this.dispatch(
            shooter.toDispatcher(),
            TriggerData(
                player = shooter as? Player,
                victim = victim,
                projectile = trident,
                location = trident.location,
                event = event,
                item = trident.item,
                velocity = trident.velocity,
                value = event.finalDamage,
                altValue = event.getDamage(EntityDamageEvent.DamageModifier.BASE)
            ),
            forceHolders = trident.getPluginMetadata(META_KEY) as? Collection<ProvidedHolder>
        )
    }
}
