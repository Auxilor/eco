package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetStatChangeEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.modules.effectssystem.external.smartpets.dispatchPetEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when a stat of one of the player's SmartPets pets goes down.
 *
 * Registered as the `sp_lose_stat` trigger.
 */
object TriggerSpLoseStat : Trigger("sp_lose_stat") {
    override val description = "Fires when a stat of one of the player's SmartPets pets goes down."

    override val categories = setOf("pets")

    override val additionalInfo = listOf(
        "Requires SmartPets Pro to be installed.",
        "Stats are TRUST, LOYALTY, HUNGER, ENERGY, AFFECTION, HAPPINESS, FEAR and ANGER, from 0 to 100."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The amount the stat went down by.",
        TriggerParameter.TEXT to "The stat that changed."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Handles `PetStatChangeEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: PetStatChangeEvent) {
        if (event.newValue >= event.oldValue) return

        dispatchPetEvent(event, -event.delta.toDouble(), event.stat.name)
    }
}
