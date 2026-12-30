package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetInteractEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.modules.effectssystem.external.smartpets.dispatchPetEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player interacts with their SmartPets pet.
 *
 * Registered as the `sp_interact` trigger.
 */
object TriggerSpInteract : Trigger("sp_interact") {
    override val description = "Fires when the player interacts with their SmartPets pet."

    override val categories = setOf("pets")

    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The level of the pet.",
        TriggerParameter.TEXT to "The type of interaction, such as FEED or PRAISE."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Handles `PetInteractEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: PetInteractEvent) {
        dispatchPetEvent(event, event.pet.level.toDouble(), event.type.name)
    }
}
