package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityToggleGlideEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the entity is gliding with an elytra.
 *
 * Registered as the `is_gliding` condition.
 */
object ConditionIsGliding : Condition<NoCompileData>("is_gliding") {
    override val description = "Passes when the entity is gliding with an elytra."

    override val categories = setOf("player")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<LivingEntity>() ?: return false

        return entity.isGliding
    }

    /**
     * Re-evaluates the affected entity's effects when [EntityToggleGlideEvent] fires, so this condition updates straight away.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityToggleGlideEvent) {
        event.entity.toDispatcher().updateEffects()
    }
}
