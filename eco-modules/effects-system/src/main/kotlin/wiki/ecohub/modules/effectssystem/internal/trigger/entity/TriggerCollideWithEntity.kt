package wiki.ecohub.modules.effectssystem.internal.trigger.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerMoveEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Trigger `collide_with_entity`, which fires when the player physically collides with a nearby entity.
 */
object TriggerCollideWithEntity : Trigger("collide_with_entity") {
    override val description = "Fires when the player physically collides with a nearby entity."

    override val categories = setOf("movement")

    override val additionalInfo = listOf(
        "Has a 500ms cooldown per unique player-entity pair to prevent rapid repeated firing."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity the player collided with.",
        TriggerParameter.LOCATION to "The player's location during the collision."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.LOCATION
    )

    private val cooldown = ConcurrentHashMap<Pair<UUID, UUID>, Long>()
    private const val COLLISION_COOLDOWN_MS = 500L

    /**
     * Dispatches this trigger from [PlayerMoveEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerMoveEvent) {
        val player = event.player

        val now = System.currentTimeMillis()
        val victims = player.getNearbyEntities(1.0, 1.0, 1.0)
            .filterIsInstance<LivingEntity>()
            .filter { it.uniqueId != player.uniqueId }

        for (victim in victims) {
            val key = player.uniqueId to victim.uniqueId

            if (cooldown.getOrDefault(key, 0L) > now) continue
            cooldown[key] = now + COLLISION_COOLDOWN_MS

            cooldown.entries.removeIf { it.value <= now }

            this.dispatch(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    victim = victim,
                    location = player.location
                )
            )
        }
    }
}
