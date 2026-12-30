package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityEvent
import org.bukkit.event.entity.EntityPotionEffectEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `potion_effect`, which fires when an entity receives a potion effect.
 */
object TriggerPotionEffect : Trigger("potion_effect") {
    override val description = "Fires when an entity receives a potion effect."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that received the effect.",
        TriggerParameter.LOCATION to "The entity's location.",
        TriggerParameter.TEXT to "The namespaced key of the potion effect type (e.g. speed, strength)."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [EntityPotionEffectEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityPotionEffectEvent) {
        if (event.newEffect == null) {
            return
        }

        val entity = (event as EntityEvent).entity as? LivingEntity ?: return

        this.dispatch(
            entity.toDispatcher(),
            TriggerData(
                player = entity as? Player,
                victim = entity,
                location = entity.location,
                event = event,
                text = event.newEffect?.run { type.key.key.lowercase() }
            )
        )
    }
}
