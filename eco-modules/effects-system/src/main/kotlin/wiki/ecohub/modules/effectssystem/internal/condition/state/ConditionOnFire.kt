package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.Entity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the entity is currently on fire.
 *
 * Registered as the `on_fire` condition.
 */
object ConditionOnFire : Condition<NoCompileData>("on_fire") {
    private val FIRE_CAUSES = setOf(
        EntityDamageEvent.DamageCause.FIRE,
        EntityDamageEvent.DamageCause.FIRE_TICK,
        EntityDamageEvent.DamageCause.HOT_FLOOR,
        EntityDamageEvent.DamageCause.LAVA
    )

    override val description = "Passes when the entity is currently on fire."
    override val categories = setOf("player", "combat")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<Entity>() ?: return false

        return entity.fireTicks > 0
    }

    /**
     * Re-evaluates the entity's effects when it takes fire, fire tick, hot floor or lava damage.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityDamageEvent) {
        if (event.cause !in FIRE_CAUSES) {
            return
        }

        event.entity.toDispatcher().updateEffects()
    }
}
