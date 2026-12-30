package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetAdoptEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.modules.effectssystem.external.smartpets.dispatchPetEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player adopts a SmartPets pet.
 *
 * Registered as the `sp_adopt_pet` trigger.
 */
object TriggerSpAdoptPet : Trigger("sp_adopt_pet") {
    override val description = "Fires when the player adopts a SmartPets pet."

    override val categories = setOf("pets")

    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The level of the pet.",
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
     * Handles `PetAdoptEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PetAdoptEvent) {
        dispatchPetEvent(event, event.pet.level.toDouble(), event.pet.type)
    }
}
