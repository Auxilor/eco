package wiki.ecohub.modules.effectssystem.internal.trigger.combat

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDeathEvent
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.entity.tryAsLivingEntity
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `kill`, which fires when the player kills an entity.
 */
object TriggerKill : Trigger("kill") {
    override val description = "Fires when the player kills an entity."

    override val categories = setOf("combat")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that was killed.",
        TriggerParameter.LOCATION to "The location of the killed entity.",
        TriggerParameter.ITEM to "The item in the killer's main hand.",
        TriggerParameter.VALUE to "The maximum health of the killed entity."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    // Resolved from the entity's own death state (rather than a snapshot taken
    // at a specific EntityDamageEvent priority) so that it correctly reflects
    // damage multiplier effects, which are applied at EventPriority.MONITOR.
    /**
     * Dispatches this trigger from [EntityDeathEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: EntityDeathEvent) {
        val victim = event.entity

        val killer = victim.killer
            ?: (event.entity.lastDamageCause as? EntityDamageByEntityEvent)
                ?.run { if (isCancelled) null else damager.tryAsLivingEntity() }
            ?: return

        this.dispatch(
            killer.toDispatcher(),
            TriggerData(
                player = killer as? Player,
                victim = victim,
                location = victim.location,
                value = victim.getAttributeValue("minecraft:max_health") ?: 0.0
            )
        )
    }

    /**
     * Dispatches this trigger for [player] killing [victim], without a death event.
     *
     * @param player The killer.
     * @param victim The entity that was killed.
     * @param allowDuplicates If the dispatch goes through even when it duplicates an earlier one.
     */
    fun force(player: Player, victim: LivingEntity, allowDuplicates: Boolean = false) {
        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                victim = victim,
                location = victim.location,
                value = victim.getAttributeValue("minecraft:max_health") ?: 0.0
            ),
            allowDuplicates = allowDuplicates
        )
    }
}
