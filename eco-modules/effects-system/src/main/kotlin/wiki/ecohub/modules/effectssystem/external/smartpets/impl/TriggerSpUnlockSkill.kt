package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetSkillUnlockEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.modules.effectssystem.external.smartpets.dispatchPetEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when one of the player's SmartPets pets unlocks a skill.
 *
 * Registered as the `sp_unlock_skill` trigger.
 */
object TriggerSpUnlockSkill : Trigger("sp_unlock_skill") {
    override val description = "Fires when one of the player's SmartPets pets unlocks a skill."

    override val categories = setOf("pets")

    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The level of the pet.",
        TriggerParameter.TEXT to "The ID of the unlocked skill."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Handles `PetSkillUnlockEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PetSkillUnlockEvent) {
        dispatchPetEvent(event, event.pet.level.toDouble(), event.skillId)
    }
}
