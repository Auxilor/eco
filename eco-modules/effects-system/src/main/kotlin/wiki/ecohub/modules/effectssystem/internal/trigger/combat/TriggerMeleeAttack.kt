package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import io.papermc.paper.event.player.PrePlayerAttackEntityEvent
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Trigger `melee_attack`, which fires when the player lands a melee hit on an entity.
 */
object TriggerMeleeAttack : Trigger("melee_attack") {
    private val dataMap = ConcurrentHashMap<UUID, Float>()

    override val description = "Fires when the player lands a melee hit on an entity."

    override val categories = setOf("combat")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that was hit.",
        TriggerParameter.LOCATION to "The victim's location at the time of the hit.",
        TriggerParameter.ITEM to "The item in the attacker's main hand.",
        TriggerParameter.VALUE to "The damage dealt.",
        TriggerParameter.ALT_VALUE to "The attack's base damage, before armour, resistance, or other modifiers."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    private val processedEventsByThread = ThreadLocal.withInitial { Collections.synchronizedSet(mutableSetOf<UUID>()) }

    private val processedEvents: MutableSet<UUID>
        get() = processedEventsByThread.get()

    /** Listeners for Paper-only events, registered only on Paper. */
    internal class PaperExclusiveListeners : Listener {
        /** Records the player's attack cooldown for one tick, before an attack lowers it. */
        @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
        fun handle(event: PrePlayerAttackEntityEvent) {
            if (!event.willAttack()) return
            dataMap[event.player.uniqueId] = event.player.attackCooldown
            plugin.scheduler.global().runLater(1) {
                dataMap.remove(event.player.uniqueId)
            }
        }
    }

    /**
     * The attack cooldown [damager] had just before its current attack, recorded on Paper for
     * one tick.
     *
     * @param damager The attacking entity.
     * @return The cooldown, or null if none was recorded.
     */
    fun getAttackCooldown(damager: Entity): Float? = dataMap[damager.uniqueId]

    /**
     * Dispatches this trigger when a living entity damages another one, except through thorns.
     *
     * Each victim is dispatched at most once while a dispatch on the same thread is running.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun handle(event: EntityDamageByEntityEvent) {
        val attacker = event.damager as? LivingEntity ?: return
        val victim = event.entity as? LivingEntity ?: return

        if (event.cause == EntityDamageEvent.DamageCause.THORNS) {
            return
        }

        if (processedEvents.contains(event.entity.uniqueId)) {
            return
        }

        processedEvents.add(event.entity.uniqueId)

        this.dispatch(
            attacker.toDispatcher(),
            TriggerData(
                player = attacker as? Player,
                victim = victim,
                location = victim.location,
                event = event,
                item = attacker.getEquippedItem(EquipmentSlot.HAND),
                value = event.finalDamage,
                altValue = event.getDamage(EntityDamageEvent.DamageModifier.BASE)
            )
        )

        processedEvents.clear()
    }
}
