package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.smartpets.activePet
import wiki.ecohub.modules.effectssystem.external.smartpets.smartPets
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Gives experience to the player's active SmartPets pet and handles level ups.
 *
 * Registered as the `sp_give_xp` effect. Reads `amount`.
 */
object EffectSpGiveXp : Effect<NoCompileData>("sp_give_xp") {
    override val description = "Gives experience to the player's active SmartPets pet and handles level ups."
    override val categories = setOf("pets")
    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of xp to give!",
            description = "The amount of experience to give.",
            type = ArgType.EXPRESSION,
            example = "25"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val pet = player.activePet ?: return false
        val amount = config.getDoubleFromExpression("amount", data).toInt()

        if (amount <= 0) {
            return false
        }

        return smartPets?.addPetExperience(player.uniqueId, pet, amount) == true
    }
}
