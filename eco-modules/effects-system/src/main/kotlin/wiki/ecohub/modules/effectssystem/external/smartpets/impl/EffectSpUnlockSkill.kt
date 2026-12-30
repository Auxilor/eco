package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.smartpets.activePet
import wiki.ecohub.modules.effectssystem.external.smartpets.smartPets
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Unlocks a skill for the player's active SmartPets pet.
 *
 * Registered as the `sp_unlock_skill` effect. Reads `skill`.
 */
object EffectSpUnlockSkill : Effect<NoCompileData>("sp_unlock_skill") {
    override val description = "Unlocks a skill for the player's active SmartPets pet."
    override val categories = setOf("pets")
    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "skill",
            message = "You must specify the skill!",
            description = "The ID of the skill to unlock.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val pet = player.activePet ?: return false

        return smartPets?.petUnlockSkill(player.uniqueId, pet, config.getString("skill").lowercase()) == true
    }
}
