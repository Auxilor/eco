package wiki.ecohub.modules.effectssystem.external.rosestacker.impl

import dev.rosewood.rosestacker.api.RoseStackerAPI
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDeathEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.trigger.TriggerDispatchEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Adds the `victim_stack_size` placeholder to dispatched triggers.
 */
object RoseStackerPlaceholderListener : Listener {
    // Long enough to outlive RoseStacker's asynchronous stack loot calculation.
    private const val CACHE_TICKS = 100L

    // RoseStacker unstacks the entity while handling its death, so the stack size has to be
    // remembered beforehand for triggers like kill and entity_death to be able to read it.
    private val stackSizes = ConcurrentHashMap<UUID, Int>()

    /**
     * Caches the stack size of a dying stacked entity for a short time.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun cacheStackSize(event: EntityDeathEvent) {
        val stacked = RoseStackerAPI.getInstance().getStackedEntity(event.entity) ?: return
        val uuid = event.entity.uniqueId

        stackSizes[uuid] = stacked.stackSize
        plugin.scheduler.global().runLater(CACHE_TICKS) { stackSizes -= uuid }
    }

    /**
     * Adds the victim's stack size, or 1 if it is not stacked, as `victim_stack_size`.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: TriggerDispatchEvent) {
        val victim = event.trigger.data.victim ?: return

        val stackSize = stackSizes[victim.uniqueId]
            ?: RoseStackerAPI.getInstance().getStackedEntity(victim)?.stackSize
            ?: 1

        event.trigger.addPlaceholder(
            NamedValue(
                "victim_stack_size",
                stackSize
            )
        )
    }
}
