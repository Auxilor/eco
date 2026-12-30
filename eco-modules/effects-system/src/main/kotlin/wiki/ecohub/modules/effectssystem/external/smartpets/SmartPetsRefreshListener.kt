package wiki.ecohub.modules.effectssystem.external.smartpets

import com.smartpets.events.PetAdoptEvent
import com.smartpets.events.PetEvolveEvent
import com.smartpets.events.PetLevelUpEvent
import com.smartpets.events.PetRemoveEvent
import com.smartpets.events.PetSkillUnlockEvent
import com.smartpets.events.PetStatChangeEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/**
 * Refreshes the owner's effects whenever a SmartPets pet changes.
 *
 * Runs at monitor priority so the pet state is final, letting the `sp_*` conditions re-evaluate.
 */
object SmartPetsRefreshListener : Listener {
    /**
     * Refreshes the owner's effects when a pet is adopted.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PetAdoptEvent) {
        event.updateOwnerEffects()
    }

    /**
     * Refreshes the owner's effects when a pet is removed.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PetRemoveEvent) {
        event.updateOwnerEffects()
    }

    /**
     * Refreshes the owner's effects when a pet is levelled up.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PetLevelUpEvent) {
        event.updateOwnerEffects()
    }

    /**
     * Refreshes the owner's effects when a pet is evolved.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PetEvolveEvent) {
        event.updateOwnerEffects()
    }

    /**
     * Refreshes the owner's effects when a pet is given a new skill.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PetSkillUnlockEvent) {
        event.updateOwnerEffects()
    }

    /**
     * Refreshes the owner's effects when a pet stat changes.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun handle(event: PetStatChangeEvent) {
        event.updateOwnerEffects()
    }
}
