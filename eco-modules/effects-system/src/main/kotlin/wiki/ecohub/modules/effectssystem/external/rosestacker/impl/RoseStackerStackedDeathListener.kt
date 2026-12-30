package wiki.ecohub.modules.effectssystem.external.rosestacker.impl

import dev.rosewood.rosestacker.event.EntityStackMultipleDeathEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.TriggerKill
import wiki.ecohub.modules.effectssystem.internal.trigger.entity.TriggerEntityDeath

/**
 * When an entire stack is killed at once, only the entity at the top of the stack dies through
 * EntityDeathEvent, so the triggers for the rest of the stack have to be fired manually.
 */
object RoseStackerStackedDeathListener : Listener {
    /**
     * Implementation notes:
     * - `plugin.scheduler.atLocation(victim.location).run`: RoseStacker calls this event asynchronously when death-event-trigger-async is enabled.
     * - `TriggerEntityDeath.force(victim, allowDuplicates = true)`: The entity at the top of the stack has already been dispatched for by the
     *   EntityDeathEvent, so these would otherwise be filtered out as duplicates.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun handle(event: EntityStackMultipleDeathEvent) {
        if (!plugin.configYml.getBool("integrations.rosestacker.trigger-per-killed-entity")) {
            return
        }

        val extraDeaths = event.entityKillCount - 1

        if (extraDeaths <= 0) {
            return
        }

        val victim = event.mainEntity
        val killer = event.killer

        plugin.scheduler.atLocation(victim.location).run {
            repeat(extraDeaths) {
                TriggerEntityDeath.force(victim, allowDuplicates = true)
                killer?.let { player -> player.runOwned { TriggerKill.force(player, victim, allowDuplicates = true) } }
            }
        }
    }
}
