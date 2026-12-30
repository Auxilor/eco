package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetRemoveEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.modules.effectssystem.external.smartpets.dispatchPetEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when one of the player's SmartPets pets is released, deleted or reset.
 *
 * Registered as the `sp_remove_pet` trigger.
 */
object TriggerSpRemovePet : Trigger("sp_remove_pet") {
    override val description = "Fires when one of the player's SmartPets pets is released, deleted or reset."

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
     * Handles `PetRemoveEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PetRemoveEvent) {
        dispatchPetEvent(event, event.pet.level.toDouble(), event.pet.type)
    }
}
