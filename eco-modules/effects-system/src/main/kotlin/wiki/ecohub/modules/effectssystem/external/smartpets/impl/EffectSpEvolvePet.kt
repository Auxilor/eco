package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.smartpets.activePet
import wiki.ecohub.modules.effectssystem.external.smartpets.smartPets
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Evolves the player's active SmartPets pet, the same as using /pet evolve.
 *
 * Registered as the `sp_evolve_pet` effect.
 */
object EffectSpEvolvePet : Effect<NoCompileData>("sp_evolve_pet") {
    override val description = "Evolves the player's active SmartPets pet, the same as using /pet evolve."
    override val categories = setOf("pets")
    override val additionalInfo = listOf(
        "Requires SmartPets Pro to be installed.",
        "The pet's level, cost and item requirements still apply."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val pet = player.activePet ?: return false

        return smartPets?.evolvePet(player, pet) == true
    }
}
