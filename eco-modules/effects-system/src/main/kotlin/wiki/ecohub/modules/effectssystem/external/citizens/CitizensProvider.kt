package wiki.ecohub.modules.effectssystem.external.citizens

import net.citizensnpcs.api.event.NPCDespawnEvent
import net.citizensnpcs.api.event.NPCSpawnEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.modules.effectssystem.external.citizens.impl.FilterNPC
import wiki.ecohub.modules.effectssystem.external.citizens.impl.TriggerLeftClickNPC
import wiki.ecohub.modules.effectssystem.external.citizens.impl.TriggerRightClickNPC
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.holder.HolderStates
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the Citizens integration's listeners, triggers and filters.
 */
class CitizensProvider : EffectsSystemProvider {
    override fun getListeners(): Collection<Listener> = listOf(NPCHolderListener)

    override fun getTriggers(): List<Trigger> = listOf(
        TriggerLeftClickNPC,
        TriggerRightClickNPC
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(FilterNPC)

    /**
     * Player NPCs fire no join, spawn or remove event, so they are tracked from Citizens' own events.
     */
    private object NPCHolderListener : Listener {
        /**
         * Tracks a spawned player NPC as a holder entity.
         *
         * @param event The event.
         */
        @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
        fun onSpawn(event: NPCSpawnEvent) {
            val entity = event.npc.entity as? Player ?: return
            HolderStates.trackEntity(entity, isNPC = true)
        }

        /**
         * Stops tracking a despawned player NPC.
         *
         * @param event The event.
         */
        @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
        fun onDespawn(event: NPCDespawnEvent) {
            val entity = event.npc.entity as? Player ?: return
            HolderStates.untrackEntity(entity, isNPC = true)
        }
    }
}
