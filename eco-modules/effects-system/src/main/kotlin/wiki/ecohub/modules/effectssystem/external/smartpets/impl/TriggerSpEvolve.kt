package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetEvolveEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.modules.effectssystem.external.smartpets.dispatchPetEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when one of the player's SmartPets pets evolves.
 *
 * Registered as the `sp_evolve` trigger.
 */
object TriggerSpEvolve : Trigger("sp_evolve") {
    override val description = "Fires when one of the player's SmartPets pets evolves."

    override val categories = setOf("pets")

    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The new evolution stage of the pet.",
        TriggerParameter.TEXT to "The type of the pet."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Handles `PetEvolveEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PetEvolveEvent) {
        dispatchPetEvent(event, event.newStage.toDouble(), event.pet.type)
    }
}
