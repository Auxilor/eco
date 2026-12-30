package wiki.ecohub.modules.effectssystem.external.paper.impl

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.Trident
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.ProjectileHitEvent
import org.bukkit.event.entity.ProjectileLaunchEvent
import wiki.ecohub.core.platform.getPluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.holders
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val META_KEY = "libreforge_trident_hit_holders"

/**
 * Trigger `trident_hit`.
 *
 * Fires when the player's thrown trident hits a block or entity.
 */
object TriggerTridentHit : Trigger("trident_hit") {
    override val description = "Fires when the player's thrown trident hits a block or entity."

    override val categories = setOf("combat")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity hit by the trident, if any.",
        TriggerParameter.PROJECTILE to "The trident projectile.",
        TriggerParameter.LOCATION to "The trident's location at impact.",
        TriggerParameter.BLOCK to "The block hit by the trident, if any.",
        TriggerParameter.VELOCITY to "The velocity of the trident at impact."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.BLOCK,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.PROJECTILE,
        TriggerParameter.VELOCITY
    )

    /**
     * Stores the shooter's holders on a thrown trident, so the hit uses the holders active at launch.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun onProjectileLaunch(event: ProjectileLaunchEvent) {
        val trident = event.entity as? Trident ?: return
        val shooter = trident.shooter as? LivingEntity ?: return

        trident.setPluginMetadata(
            META_KEY,
            shooter.toDispatcher().holders
        )
    }

    /**
     * Dispatches this trigger from [ProjectileHitEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: ProjectileHitEvent) {
        val trident = event.entity as? Trident ?: return
        val shooter = trident.shooter as? LivingEntity ?: return

        @Suppress("UNCHECKED_CAST")
        this.dispatch(
            shooter.toDispatcher(),
            TriggerData(
                player = shooter as? Player,
                projectile = trident,
                location = trident.location,
                block = event.hitBlock,
                event = event,
                velocity = trident.velocity
            ),
            forceHolders = trident.getPluginMetadata(META_KEY) as? Collection<ProvidedHolder>
        )
    }

    /**
     * Dispatches this trigger from [EntityDamageByEntityEvent].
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
                location = trident.location,
                event = event,
                velocity = trident.velocity,
                projectile = trident
            ),
            forceHolders = trident.getPluginMetadata(META_KEY) as? Collection<ProvidedHolder>
        )
    }
}
