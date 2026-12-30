package wiki.ecohub.modules.effectssystem.external.mythicmobs.impl.trigger

import io.lumine.mythic.bukkit.events.MythicDamageEvent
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
 * Trigger `mm_take_damage`.
 *
 * Fires when a player or entity takes damage from a MythicMobs mob.
 */
object TriggerTakeMythicDamage : Trigger("mm_take_damage") {
    override val aliases = setOf("take_mythic_damage")

    override val description = "Fires when a player or entity takes damage from a MythicMobs mob."

    override val categories = setOf("combat")

    override val additionalInfo = listOf(
        "Requires MythicMobs to be installed."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The MythicMobs entity that dealt the damage.",
        TriggerParameter.LOCATION to "The attacker's location.",
        TriggerParameter.VALUE to "The damage dealt.",
        TriggerParameter.ALT_VALUE to "For vanilla damage, the base damage before armour, resistance, or other modifiers. Equal to the value for non-vanilla damage."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    // Handler for non-vanilla damage, custom projectiles or lightning 'triggered' by MythicMobs.
    /**
     * Dispatches this trigger from [MythicDamageEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handleNonVanillaDamage(event: MythicDamageEvent) {
        val caster = event.caster?.entity?.bukkitEntity?.tryAsLivingEntity() ?: return
        val victim = event.target?.bukkitEntity ?: return
        this.dispatch(
            victim.toDispatcher(),
            TriggerData(
                player = victim as? Player,
                victim = caster,
                location = caster.location,
                event = event,
                value = event.damage,
                altValue = event.damage
            )
        )
    }

    // Handler for vanilla damage, swords and bows etc. (by MythicMobs).
    /**
     * Dispatches this trigger from [EntityDamageByEntityEvent] when the damager is a MythicMobs mob.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handleVanillaDamage(event: EntityDamageByEntityEvent) {
        val caster = event.damager.tryAsLivingEntity() ?: return
        if (!caster.isMythicMob()) return
        val victim = event.entity
        this.dispatch(
            victim.toDispatcher(),
            TriggerData(
                player = victim as? Player,
                victim = caster,
                location = caster.location,
                event = event,
                value = event.damage,
                altValue = event.getDamage(EntityDamageEvent.DamageModifier.BASE)
            )
        )
    }

}
